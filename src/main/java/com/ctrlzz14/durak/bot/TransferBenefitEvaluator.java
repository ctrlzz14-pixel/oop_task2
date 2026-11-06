package com.ctrlzz14.durak.bot;

import com.ctrlzz14.durak.model.Card;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.rules.CardRules;
import com.ctrlzz14.durak.rules.MoveValidator;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Эвристическая оценка выгоды перевода атаки.
 *
 * <p>Перевод выгоден, если следующему игроку нечем отбить переведённые карты
 * или у него почти нет подходящих карт. При этом учитывается стоимость карты:
 * козыри и старшие достоинства тратить невыгодно.</p>
 */
public final class TransferBenefitEvaluator {

    /**
     * Оценивает перевод конкретной карты.
     *
     * @param state состояние партии
     * @param card карта перевода
     * @return оценка выгоды
     */
    public TransferEvaluation evaluate(GameState state, Card card) {
        Player next = state.nextPlayer(state.defender());
        long defenseCount = next.hand().cards().stream()
                .filter(candidate -> CardRules.beats(card, candidate, state.trumpSuit()))
                .count();
        int cost = cardCost(card, state);
        int pressure = Math.max(0, next.cardCount() - (int) defenseCount);
        int benefit;
        if (defenseCount == 0) {
            benefit = 120 - cost + pressure * 4;
        } else if (defenseCount == 1) {
            benefit = 45 - cost + pressure * 3;
        } else {
            benefit = -cost + pressure;
        }
        return new TransferEvaluation(card, benefit, (int) defenseCount, cost);
    }

    /**
     * Выбирает наиболее выгодный допустимый перевод.
     *
     * @param state состояние партии
     * @param validator валидатор ходов
     * @return лучший выгодный перевод или пустой результат
     */
    public Optional<TransferEvaluation> bestTransfer(GameState state, MoveValidator validator) {
        List<Card> legal = validator.legalTransferCards(state.defender());
        if (legal.isEmpty() || state.players().size() < 3) {
            return Optional.empty();
        }
        return legal.stream()
                .map(card -> evaluate(state, card))
                .filter(TransferEvaluation::isBeneficial)
                .max(Comparator.comparingInt(TransferEvaluation::benefit)
                        .thenComparingInt(evaluation -> -evaluation.cost()));
    }

    /**
     * Возвращает условную стоимость карты.
     *
     * @param card карта
     * @param state состояние партии
     * @return стоимость
     */
    public int cardCost(Card card, GameState state) {
        int rankCost = card.rank().power();
        return card.isTrump(state.trumpSuit()) ? rankCost + 10 : rankCost;
    }
}
