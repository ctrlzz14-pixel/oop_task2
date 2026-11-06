package com.ctrlzz14.durak.bot;

import com.ctrlzz14.durak.model.Card;

/**
 * Оценка выгоды перевода атаки конкретной картой.
 *
 * @param card карта перевода
 * @param benefit итоговая выгода; положительное значение означает, что перевод выгоден
 * @param nextDefenseCount сколько карт следующего игрока могут отбить перевод
 * @param cost условная стоимость карты для переводящего
 */
public record TransferEvaluation(Card card, int benefit, int nextDefenseCount, int cost) {

    /**
     * Проверяет, выгоден ли перевод.
     *
     * @return {@code true}, если выгода положительна
     */
    public boolean isBeneficial() {
        return benefit > 0;
    }
}
