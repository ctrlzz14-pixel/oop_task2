package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.move.Move;
import com.ctrlzz14.durak.support.BotGames;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Воспроизведение партии по журналу")
class GameReplayTest {

    @Test
    @DisplayName("приводит к тому же результату и состоянию")
    void reproducesFinishedGame() {
        GameEngine original = BotGames.play(3, 2024L);
        GameRecord record = SnapshotMapper.toRecord(original);

        GameEngine replayed = GameReplay.replay(record);

        assertEquals(original.state().result().orElseThrow().reason(),
                replayed.state().result().orElseThrow().reason());
        assertEquals(original.state().result().orElseThrow().winners().stream().map(Player::id).toList(),
                replayed.state().result().orElseThrow().winners().stream().map(Player::id).toList());
        assertEquals(original.state().result().orElseThrow().losers().stream().map(Player::id).toList(),
                replayed.state().result().orElseThrow().losers().stream().map(Player::id).toList());
        assertEquals(original.state().deck().cards(), replayed.state().deck().cards());
        assertEquals(original.state().discardPile().cards(), replayed.state().discardPile().cards());
        assertEquals(original.state().players().stream().map(player -> player.hand().cards()).toList(),
                replayed.state().players().stream().map(player -> player.hand().cards()).toList());
        assertEquals(signatures(original.moves()), signatures(replayed.moves()));
        assertEquals(original.journal().size(), replayed.journal().size());
    }

    @Test
    @DisplayName("воспроизводит партию только из журнала ходов")
    void reproducesJournalOnly() {
        GameEngine original = BotGames.play(2, 11L);

        GameEngine replayed = GameReplay.replay(SnapshotMapper.toRecord(original).journal());

        assertEquals(original.state().result().orElseThrow().reason(),
                replayed.state().result().orElseThrow().reason());
        assertEquals(signatures(original.moves()), signatures(replayed.moves()));
    }

    private static List<String> signatures(List<Move> moves) {
        return moves.stream()
                .map(move -> move.type() + ":" + move.player().id() + ":" + move.cards())
                .toList();
    }
}
