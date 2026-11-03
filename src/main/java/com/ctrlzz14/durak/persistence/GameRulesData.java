package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.model.TrumpMode;

/**
 * Правила партии в JSON-представлении.
 *
 * @param trumpMode режим козыря
 * @param initialHandSize размер начальной руки
 * @param minHandSize минимальный размер руки после добора
 * @param stalemateLimit число раундов без прогресса до тупика
 */
public record GameRulesData(
        TrumpMode trumpMode,
        int initialHandSize,
        int minHandSize,
        int stalemateLimit
) {
}
