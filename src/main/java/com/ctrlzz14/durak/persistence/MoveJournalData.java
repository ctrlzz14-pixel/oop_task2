package com.ctrlzz14.durak.persistence;

import java.util.List;

/**
 * Журнал ходов, достаточный для воспроизведения партии с начала.
 *
 * @param seed зерно генератора
 * @param rules правила партии
 * @param playerNames имена игроков
 * @param moves последовательность ходов
 */
public record MoveJournalData(
        long seed,
        GameRulesData rules,
        List<String> playerNames,
        List<MoveData> moves
) {
}
