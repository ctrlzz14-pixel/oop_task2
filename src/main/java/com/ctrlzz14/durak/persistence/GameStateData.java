package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.model.GamePhase;
import com.ctrlzz14.durak.model.Suit;

import java.util.List;

/**
 * Полный снимок состояния партии для сохранения в JSON.
 *
 * @param rules правила партии
 * @param seed зерно генератора
 * @param players игроки и их руки
 * @param deck карты колоды сверху вниз
 * @param tableAttacks атакующие карты на столе
 * @param tableDefenses отбивающие карты на столе
 * @param discardPile карты в отбое
 * @param trumpSuit козырная масть
 * @param trumpCard карта-козырь; может быть {@code null} для закрытого козыря
 * @param phase текущая фаза
 * @param attackerId идентификатор атакующего
 * @param defenderId идентификатор защищающегося
 * @param cardsThrownInSegment карт выложено в текущем отрезке
 * @param segmentLimit лимит карт в текущем отрезке
 * @param roundNumber номер раунда
 * @param roundsWithoutProgress число раундов без прогресса
 * @param result результат завершённой партии; может быть {@code null}
 * @param transferBaseCard карта, по которой можно перевести атаку; может быть {@code null}
 */
public record GameStateData(
        GameRulesData rules,
        long seed,
        List<PlayerData> players,
        List<CardData> deck,
        List<CardData> tableAttacks,
        List<CardData> tableDefenses,
        List<CardData> discardPile,
        Suit trumpSuit,
        CardData trumpCard,
        GamePhase phase,
        int attackerId,
        int defenderId,
        int cardsThrownInSegment,
        int segmentLimit,
        int roundNumber,
        int roundsWithoutProgress,
        GameResultData result,
        CardData transferBaseCard
) {
}
