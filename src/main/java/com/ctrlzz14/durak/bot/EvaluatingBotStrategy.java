package com.ctrlzz14.durak.bot;

import com.ctrlzz14.durak.model.Card;
import com.ctrlzz14.durak.model.GamePhase;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Suit;
import com.ctrlzz14.durak.move.Move;
import com.ctrlzz14.durak.rules.MoveValidator;
import com.ctrlzz14.durak.strategy.PlayerStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Компьютерный игрок, оценивающий выгоду перевода атаки.
 *
 * <p>В атаке и защите стратегия придерживается простых правил, а перевод
 * выполняет только тогда, когда {@link TransferBenefitEvaluator} считает его
 * выгодным: следующему игроку нечем отбиваться или его защита слишком дорога.</p>
 */
public final class EvaluatingBotStrategy implements PlayerStrategy {

    private final String title;
    private final TransferBenefitEvaluator evaluator;

    /**
     * Создаёт стратегию.
     *
     * @param title имя игрока
     */
    public EvaluatingBotStrategy(String title) {
        this(title, new TransferBenefitEvaluator());
    }

    /**
     * Создаёт стратегию с заданным оценщиком перевода.
     *
     * @param title имя игрока
     * @param evaluator оценщик перевода
     */
    public EvaluatingBotStrategy(String title, TransferBenefitEvaluator evaluator) {
        this.title = title;
        this.evaluator = evaluator;
    }

    /**
     * Возвращает имя игрока.
     *
     * @return имя игрока
     */
    public String title() {
        return title;
    }

    @Override
    public Move chooseMove(GameState state, MoveValidator validator) {
        if (state.phase() == GamePhase.DEFENSE) {
            return chooseDefense(state, validator);
        }
        return chooseAttack(state, validator);
    }

    @Override
    public Optional<Move> chooseTransfer(GameState state, MoveValidator validator) {
        return evaluator.bestTransfer(state, validator)
                .map(evaluation -> Move.transfer(state.defender(), List.of(evaluation.card())));
    }

    private Move chooseAttack(GameState state, MoveValidator validator) {
        List<Card> legal = validator.legalAttackCards(state.attacker());
        if (legal.isEmpty()) {
            return Move.endAttack(state.attacker());
        }
        Card lowest = lowestCard(legal, state.trumpSuit());
        List<Card> attack = new ArrayList<>();
        attack.add(lowest);
        int limit = state.segmentLimit() - state.cardsThrownInSegment();
        for (Card card : legal) {
            if (attack.size() >= limit) {
                break;
            }
            if (card.rank() == lowest.rank() && !attack.contains(card)) {
                attack.add(card);
            }
        }
        return Move.attack(state.attacker(), attack);
    }

    private Move chooseDefense(GameState state, MoveValidator validator) {
        List<Card> legal = validator.legalDefenseCards(state.defender());
        if (legal.isEmpty()) {
            return Move.take(state.defender());
        }
        return Move.defend(state.defender(), cheapestCard(legal, state.trumpSuit()));
    }

    private Card lowestCard(List<Card> cards, Suit trumpSuit) {
        List<Card> plain = cards.stream().filter(card -> !card.isTrump(trumpSuit)).toList();
        List<Card> source = plain.isEmpty() ? cards : plain;
        return source.stream()
                .min(Comparator.comparingInt(card -> card.rank().power()))
                .orElseThrow();
    }

    private Card cheapestCard(List<Card> cards, Suit trumpSuit) {
        List<Card> plain = cards.stream().filter(card -> !card.isTrump(trumpSuit)).toList();
        List<Card> source = plain.isEmpty() ? cards : plain;
        return source.stream()
                .min(Comparator.comparingInt((Card card) -> card.rank().power())
                        .thenComparingInt(card -> card.suit().ordinal()))
                .orElseThrow();
    }
}
