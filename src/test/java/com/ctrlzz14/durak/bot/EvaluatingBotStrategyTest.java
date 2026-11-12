package com.ctrlzz14.durak.bot;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.Card;
import com.ctrlzz14.durak.model.Rank;
import com.ctrlzz14.durak.model.Suit;
import com.ctrlzz14.durak.model.TrumpMode;
import com.ctrlzz14.durak.move.Move;
import com.ctrlzz14.durak.rules.MoveValidator;
import com.ctrlzz14.durak.support.TestGame;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Бот с оценкой перевода")
class EvaluatingBotStrategyTest {

    private final TransferBenefitEvaluator evaluator = new TransferBenefitEvaluator();

    @Test
    @DisplayName("переводит, если следующему игроку нечем отбиться")
    void transfersWhenNextPlayerCannotDefend() {
        GameEngine engine = transferState(new Card(Rank.NINE, Suit.DIAMONDS));
        MoveValidator validator = new MoveValidator(engine.state());
        Card tenHearts = new Card(Rank.TEN, Suit.HEARTS);

        TransferEvaluation evaluation = evaluator.evaluate(engine.state(), tenHearts);
        Optional<Move> transfer = new EvaluatingBotStrategy("Бот")
                .chooseTransfer(engine.state(), validator);

        assertTrue(evaluation.isBeneficial());
        assertEquals(0, evaluation.nextDefenseCount());
        assertEquals(Move.transfer(engine.state().defender(), List.of(tenHearts)), transfer.orElseThrow());
    }

    @Test
    @DisplayName("не переводит, если следующему игроку выгодно отбиваться")
    void keepsAttackWhenNextPlayerHasCheapDefense() {
        GameEngine engine = transferState(
                new Card(Rank.QUEEN, Suit.HEARTS),
                new Card(Rank.KING, Suit.HEARTS),
                new Card(Rank.ACE, Suit.HEARTS));
        MoveValidator validator = new MoveValidator(engine.state());

        Optional<TransferEvaluation> best = evaluator.bestTransfer(engine.state(), validator);
        Optional<Move> transfer = new EvaluatingBotStrategy("Бот")
                .chooseTransfer(engine.state(), validator);

        assertTrue(best.isEmpty());
        assertFalse(transfer.isPresent());
    }

    @Test
    @DisplayName("в атаке выбирает допустимый ход")
    void choosesLegalAttack() {
        Card sixHearts = new Card(Rank.SIX, Suit.HEARTS);
        Card sevenHearts = new Card(Rank.SEVEN, Suit.HEARTS);
        GameEngine engine = TestGame.create()
                .trump(Suit.HEARTS, TrumpMode.OPEN)
                .player("Атакующий", sixHearts, sevenHearts)
                .player("Защищающийся", new Card(Rank.EIGHT, Suit.HEARTS))
                .build();
        MoveValidator validator = new MoveValidator(engine.state());

        Move move = new EvaluatingBotStrategy("Бот").chooseMove(engine.state(), validator);

        assertTrue(validator.legalAttackCards(engine.state().attacker()).containsAll(move.cards()));
    }

    private static GameEngine transferState(Card... nextCards) {
        Card sixHearts = new Card(Rank.SIX, Suit.HEARTS);
        Card eightHearts = new Card(Rank.EIGHT, Suit.HEARTS);
        Card tenHearts = new Card(Rank.TEN, Suit.HEARTS);
        Card[] next = new Card[nextCards.length + 1];
        next[0] = new Card(Rank.TEN, Suit.CLUBS);
        System.arraycopy(nextCards, 0, next, 1, nextCards.length);
        GameEngine engine = TestGame.create()
                .trump(Suit.HEARTS, TrumpMode.OPEN)
                .player("Атакующий", sixHearts, new Card(Rank.SEVEN, Suit.DIAMONDS))
                .player("Защищающийся", eightHearts, tenHearts, new Card(Rank.SEVEN, Suit.CLUBS))
                .player("Следующий", next)
                .build();
        engine.attack(engine.state().attacker(), sixHearts);
        engine.defend(engine.state().defender(), eightHearts);
        return engine;
    }
}
