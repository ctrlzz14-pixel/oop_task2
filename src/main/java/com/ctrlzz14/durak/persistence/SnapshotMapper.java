package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.Card;
import com.ctrlzz14.durak.model.Deck;
import com.ctrlzz14.durak.model.DiscardPile;
import com.ctrlzz14.durak.model.GameResult;
import com.ctrlzz14.durak.model.GameRules;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.model.Table;
import com.ctrlzz14.durak.move.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Преобразование игровых объектов в JSON-представление и обратно.
 */
public final class SnapshotMapper {

    private SnapshotMapper() {
    }

    /**
     * Создаёт сохраняемую запись партии.
     *
     * @param engine движок партии
     * @return снимок состояния и журнал ходов
     */
    public static GameRecord toRecord(GameEngine engine) {
        Objects.requireNonNull(engine, "Движок не должен быть null");
        GameState state = engine.state();
        List<String> names = state.players().stream().map(Player::name).toList();
        MoveJournalData journal = new MoveJournalData(
                state.seed(),
                toData(state.rules()),
                names,
                engine.moves().stream().map(SnapshotMapper::toData).toList());
        return new GameRecord(toData(state), journal);
    }

    /**
     * Преобразует состояние партии в снимок.
     *
     * @param state состояние партии
     * @return снимок состояния
     */
    public static GameStateData toData(GameState state) {
        Objects.requireNonNull(state, "Состояние не должно быть null");
        return new GameStateData(
                toData(state.rules()),
                state.seed(),
                state.players().stream().map(SnapshotMapper::toData).toList(),
                state.deck().cards().stream().map(SnapshotMapper::toData).toList(),
                state.table().attackCards().stream().map(SnapshotMapper::toData).toList(),
                state.table().defenseCards().stream().map(SnapshotMapper::toData).toList(),
                state.discardPile().cards().stream().map(SnapshotMapper::toData).toList(),
                state.trumpSuit(),
                state.trumpCard().map(SnapshotMapper::toData).orElse(null),
                state.phase(),
                state.attacker().id(),
                state.defender().id(),
                state.cardsThrownInSegment(),
                state.segmentLimit(),
                state.roundNumber(),
                state.roundsWithoutProgress(),
                state.result().map(SnapshotMapper::toData).orElse(null),
                state.transferBaseCard().map(SnapshotMapper::toData).orElse(null));
    }

    /**
     * Восстанавливает состояние партии из снимка.
     *
     * @param data снимок состояния
     * @return состояние партии
     */
    public static GameState toState(GameStateData data) {
        Objects.requireNonNull(data, "Снимок состояния не должен быть null");
        List<Player> players = data.players().stream()
                .map(player -> new Player(player.id(), player.name(),
                        player.hand().stream().map(SnapshotMapper::toCard).toList()))
                .toList();

        Deck deck = new Deck(data.deck().stream().map(SnapshotMapper::toCard).toList());
        Table table = new Table();
        data.tableAttacks().forEach(card -> table.addAttack(toCard(card)));
        data.tableDefenses().forEach(card -> table.addDefense(toCard(card)));
        DiscardPile discardPile = new DiscardPile();
        discardPile.addAll(data.discardPile().stream().map(SnapshotMapper::toCard).toList());

        GameState.Builder builder = GameState.builder()
                .players(players)
                .deck(deck)
                .table(table)
                .discardPile(discardPile)
                .rules(toRules(data.rules()))
                .seed(data.seed())
                .trump(data.trumpSuit(), data.trumpCard() == null ? null : toCard(data.trumpCard()))
                .phase(data.phase())
                .roles(playerById(players, data.attackerId()), playerById(players, data.defenderId()))
                .segment(data.cardsThrownInSegment(), data.segmentLimit())
                .roundNumber(data.roundNumber())
                .roundsWithoutProgress(data.roundsWithoutProgress())
                .transferBaseCard(data.transferBaseCard() == null ? null : toCard(data.transferBaseCard()));

        if (data.result() != null) {
            builder.result(toResult(data.result(), players));
        }
        return builder.build();
    }

    /**
     * Создаёт движок для загруженного состояния.
     *
     * @param data снимок состояния
     * @return движок партии
     */
    public static GameEngine toEngine(GameStateData data) {
        GameState state = toState(data);
        return new GameEngine(state, new com.ctrlzz14.durak.random.GameRandom(state.seed()));
    }

    /**
     * Преобразует правила в JSON-представление.
     *
     * @param rules правила
     * @return данные правил
     */
    public static GameRulesData toData(GameRules rules) {
        return new GameRulesData(rules.trumpMode(), rules.initialHandSize(),
                rules.minHandSize(), rules.stalemateLimit());
    }

    /**
     * Восстанавливает правила из JSON-представления.
     *
     * @param data данные правил
     * @return правила
     */
    public static GameRules toRules(GameRulesData data) {
        return GameRules.builder()
                .trumpMode(data.trumpMode())
                .initialHandSize(data.initialHandSize())
                .minHandSize(data.minHandSize())
                .stalemateLimit(data.stalemateLimit())
                .build();
    }

    /**
     * Преобразует игрока в JSON-представление.
     *
     * @param player игрок
     * @return данные игрока
     */
    public static PlayerData toData(Player player) {
        return new PlayerData(player.id(), player.name(),
                player.hand().cards().stream().map(SnapshotMapper::toData).toList());
    }

    /**
     * Преобразует карту в JSON-представление.
     *
     * @param card карта
     * @return данные карты
     */
    public static CardData toData(Card card) {
        return new CardData(card.rank(), card.suit());
    }

    /**
     * Восстанавливает карту из JSON-представления.
     *
     * @param data данные карты
     * @return карта
     */
    public static Card toCard(CardData data) {
        Objects.requireNonNull(data, "Данные карты не должны быть null");
        return new Card(data.rank(), data.suit());
    }

    /**
     * Преобразует результат в JSON-представление.
     *
     * @param result результат
     * @return данные результата
     */
    public static GameResultData toData(GameResult result) {
        return new GameResultData(
                result.winners().stream().map(Player::id).toList(),
                result.losers().stream().map(Player::id).toList(),
                result.reason());
    }

    /**
     * Восстанавливает результат из JSON-представления.
     *
     * @param data данные результата
     * @param players игроки партии
     * @return результат
     */
    public static GameResult toResult(GameResultData data, List<Player> players) {
        List<Player> winners = data.winnerIds().stream()
                .map(id -> playerById(players, id))
                .toList();
        List<Player> losers = data.loserIds().stream()
                .map(id -> playerById(players, id))
                .toList();
        return new GameResult(winners, losers, data.reason());
    }

    /**
     * Преобразует ход в JSON-представление.
     *
     * @param move ход
     * @return данные хода
     */
    public static MoveData toData(Move move) {
        return new MoveData(move.type(), move.player().id(),
                move.cards().stream().map(SnapshotMapper::toData).toList());
    }

    /**
     * Восстанавливает ход из JSON-представления.
     *
     * @param data данные хода
     * @param players игроки партии
     * @return ход
     */
    public static Move toMove(MoveData data, List<Player> players) {
        List<Card> cards = data.cards().stream().map(SnapshotMapper::toCard).toList();
        return new Move(data.type(), playerById(players, data.playerId()), cards);
    }

    /**
     * Возвращает игрока по идентификатору.
     *
     * @param players игроки
     * @param id идентификатор
     * @return игрок
     */
    public static Player playerById(List<Player> players, int id) {
        Optional<Player> found = players.stream()
                .filter(player -> player.id() == id)
                .findFirst();
        return found.orElseThrow(() -> new IllegalArgumentException("Игрок с id=" + id + " не найден"));
    }

    /**
     * Объединяет два списка ходов.
     *
     * @param first первые ходы
     * @param second следующие ходы
     * @return объединённый список
     */
    public static List<MoveData> concatMoves(List<MoveData> first, List<MoveData> second) {
        List<MoveData> result = new ArrayList<>(first);
        result.addAll(second);
        return List.copyOf(result);
    }
}
