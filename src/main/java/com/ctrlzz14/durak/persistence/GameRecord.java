package com.ctrlzz14.durak.persistence;

/**
 * Сохраняемая партия: снимок состояния и журнал ходов.
 *
 * @param state снимок состояния
 * @param journal журнал ходов
 */
public record GameRecord(GameStateData state, MoveJournalData journal) {
}
