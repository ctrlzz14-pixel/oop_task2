package com.ctrlzz14.durak.persistence;

import java.util.List;

/**
 * Игрок и его рука в JSON-представлении.
 *
 * @param id идентификатор игрока
 * @param name имя игрока
 * @param hand карты в руке
 */
public record PlayerData(int id, String name, List<CardData> hand) {
}
