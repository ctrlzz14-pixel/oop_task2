package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.move.MoveType;

import java.util.List;

/**
 * Ход игрока в журнале воспроизведения.
 *
 * @param type тип хода
 * @param playerId идентификатор игрока
 * @param cards карты хода
 */
public record MoveData(MoveType type, int playerId, List<CardData> cards) {
}
