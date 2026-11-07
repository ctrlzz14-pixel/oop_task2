package com.ctrlzz14.durak.tournament;

import com.ctrlzz14.durak.model.EndReason;

import java.util.List;

/**
 * Итог одной партии турнира.
 *
 * @param seed зерно партии
 * @param winners имена победителей
 * @param losers имена проигравших
 * @param reason причина завершения
 * @param rounds число сыгранных раундов
 * @param events число событий в журнале
 * @param moves число ходов
 */
public record GameOutcome(
        long seed,
        List<String> winners,
        List<String> losers,
        EndReason reason,
        int rounds,
        int events,
        int moves
) {
}
