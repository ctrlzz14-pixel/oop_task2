package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.Card;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.model.Rank;
import com.ctrlzz14.durak.model.Suit;
import com.ctrlzz14.durak.model.TrumpMode;
import com.ctrlzz14.durak.support.BotGames;
import com.ctrlzz14.durak.support.TestGame;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Снимок состояния партии")
class SnapshotMapperTest {

    @Test
    @DisplayName("восстанавливает завершённую партию без потери результата")
    void restoresFinishedGame() {
        GameEngine engine = BotGames.play(3, 42L);
        GameStateData data = SnapshotMapper.toData(engine.state());

        GameState restored = SnapshotMapper.toState(data);

        assertEquals(engine.state().phase(), restored.phase());
        assertEquals(engine.state().roundNumber(), restored.roundNumber());
        assertEquals(engine.state().attacker().id(), restored.attacker().id());
        assertEquals(engine.state().defender().id(), restored.defender().id());
        assertEquals(engine.state().deck().cards(), restored.deck().cards());
        assertEquals(engine.state().discardPile().cards(), restored.discardPile().cards());
        assertEquals(engine.state().table().allCards(), restored.table().allCards());
        assertEquals(engine.state().players().stream().map(Player::id).toList(),
                restored.players().stream().map(Player::id).toList());
        assertEquals(engine.state().players().stream().map(player -> player.hand().cards()).toList(),
                restored.players().stream().map(player -> player.hand().cards()).toList());
        assertEquals(engine.state().result().orElseThrow().reason(),
                restored.result().orElseThrow().reason());
        assertEquals(engine.state().result().orElseThrow().winners().stream().map(Player::id).toList(),
                restored.result().orElseThrow().winners().stream().map(Player::id).toList());
    }

    @Test
    @DisplayName("сохраняет карты стола, роли и доступный перевод")
    void keepsTableRolesAndTransferOffer() {
        Card sixHearts = new Card(Rank.SIX, Suit.HEARTS);
        Card tenHearts = new Card(Rank.TEN, Suit.HEARTS);
        GameEngine engine = TestGame.create()
                .trump(Suit.SPADES, TrumpMode.OPEN)
                .player("Атакующий", sixHearts, new Card(Rank.SEVEN, Suit.CLUBS))
                .player("Защищающийся", tenHearts, new Card(Rank.KING, Suit.HEARTS))
                .build();
        engine.attack(engine.state().attacker(), sixHearts);
        engine.defend(engine.state().defender(), tenHearts);

        GameStateData data = SnapshotMapper.toData(engine.state());
        GameState restored = SnapshotMapper.toState(data);

        assertEquals(List.of(sixHearts), restored.table().attackCards());
        assertEquals(List.of(tenHearts), restored.table().defenseCards());
        assertTrue(restored.isTransferAvailable());
        assertEquals(sixHearts, restored.transferBaseCard().orElseThrow());
        assertEquals(1, restored.cardsThrownInSegment());
    }

    @Test
    @DisplayName("запись партии содержит все выполненные ходы")
    void recordContainsMoves() {
        GameEngine engine = BotGames.play(3, 77L);

        GameRecord record = SnapshotMapper.toRecord(engine);

        assertEquals(engine.moves().size(), record.journal().moves().size());
        assertEquals(engine.state().seed(), record.journal().seed());
        assertEquals(engine.state().players().stream().map(Player::name).toList(),
                record.journal().playerNames());
    }
}
