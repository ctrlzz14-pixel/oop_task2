package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.model.EndReason;

import java.util.List;

/**
 * Результат завершённой партии в JSON-представлении.
 *
 * @param winnerIds идентификаторы победителей
 * @param loserIds идентификаторы проигравших
 * @param reason причина завершения
 */
public record GameResultData(List<Integer> winnerIds, List<Integer> loserIds, EndReason reason) {
}
