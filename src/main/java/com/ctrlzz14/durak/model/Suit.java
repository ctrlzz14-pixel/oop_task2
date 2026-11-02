package com.ctrlzz14.durak.model;

/**
 * Масть карты.
 *
 * <p>В игре используются четыре масти, как в стандартной колоде из 36 карт.
 * Порядок объявления констант имеет смыслового значения только для отображения
 * карт в интерфейсе; правила сравнения карт оперируют понятием «козырная масть»
 * и явно передают нужную масть параметром, поэтому никакой «старшей» масти
 * в правилах нет.</p>
 */
public enum Suit {

    /** Червовая масть (красная). */
    HEARTS("♥", "Черви", "Червей"),
    /** Бубновая масть (красная). */
    DIAMONDS("♦", "Бубны", "Бубн"),
    /** Трефовая масть (чёрная). */
    CLUBS("♣", "Трефы", "Треф"),
    /** Пиковая масть (чёрная). */
    SPADES("♠", "Пики", "Пик");

    private final String symbol;
    private final String russianName;
    private final String russianNameGenitive;

    Suit(String symbol, String russianName, String russianNameGenitive) {
        this.symbol = symbol;
        this.russianName = russianName;
        this.russianNameGenitive = russianNameGenitive;
    }

    /**
     * Возвращает короткий графический символ масти.
     *
     * @return символ масти, например {@code "♥"}
     */
    public String symbol() {
        return symbol;
    }

    /**
     * Возвращает русское название масти.
     *
     * @return название масти, например {@code "Черви"}
     */
    public String russianName() {
        return russianName;
    }

    /**
     * Возвращает русское название масти в родительном падеже.
     *
     * <p>Такая форма используется в названиях карт: «6 червей», «10 пик».</p>
     *
     * @return название масти в родительном падеже, например {@code "Червей"}
     */
    public String russianNameGenitive() {
        return russianNameGenitive;
    }

    /**
     * Возвращает символ масти.
     *
     * @return символ масти
     */
    @Override
    public String toString() {
        return symbol;
    }
}
