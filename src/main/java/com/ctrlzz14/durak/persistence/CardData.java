package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.model.Rank;
import com.ctrlzz14.durak.model.Suit;

/**
 * Карта в JSON-представлении.
 *
 * @param rank достоинство
 * @param suit масть
 */
public record CardData(Rank rank, Suit suit) {
}
