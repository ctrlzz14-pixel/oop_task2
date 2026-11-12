package com.ctrlzz14.durak.tournament;

import com.ctrlzz14.durak.model.GameRules;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Турнир компьютерных игроков")
class TournamentRunnerTest {

    @Test
    @DisplayName("параллельный запуск даёт те же результаты, что и последовательный")
    void parallelMatchesSequential() {
        TournamentRunner runner = new TournamentRunner(GameRules.standard(), 3);

        List<GameOutcome> sequential = runner.runSequential(100L, 6);
        List<GameOutcome> parallel = runner.runParallel(100L, 6);

        assertEquals(sequential, parallel);
    }

    @Test
    @DisplayName("каждая партия завершается и содержит ходы")
    void everyGameFinishes() {
        TournamentRunner runner = new TournamentRunner(GameRules.standard(), 4);

        List<GameOutcome> outcomes = runner.runSequential(1L, 5);

        assertEquals(5, outcomes.size());
        assertTrue(outcomes.stream().allMatch(outcome -> !outcome.winners().isEmpty()));
        assertTrue(outcomes.stream().allMatch(outcome -> outcome.moves() > 0));
        assertTrue(outcomes.stream().allMatch(outcome -> outcome.rounds() > 0));
    }

    @Test
    @DisplayName("статистика считает партии, победы и причины завершения")
    void computesStats() {
        TournamentRunner runner = new TournamentRunner(GameRules.standard(), 3);
        List<GameOutcome> outcomes = runner.runSequential(7L, 10);

        TournamentStats stats = TournamentStats.from(outcomes);

        assertEquals(10, stats.games());
        assertEquals(10L, stats.endings().values().stream().mapToLong(Long::longValue).sum());
        assertTrue(stats.averageRounds() > 0);
        assertFalse(stats.wins().isEmpty());
        assertTrue(stats.format().contains("Турнир: партий 10"));
    }

    @Test
    @DisplayName("проверяет параметры запуска")
    void validatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> new TournamentRunner(GameRules.standard(), 1));
        assertThrows(IllegalArgumentException.class, () -> new TournamentRunner(GameRules.standard(), 6));
        TournamentRunner runner = new TournamentRunner(GameRules.standard(), 2);
        assertThrows(IllegalArgumentException.class, () -> runner.runSequential(1L, 0));
        assertThrows(IllegalArgumentException.class, () -> runner.runParallel(1L, -1));
    }
}
