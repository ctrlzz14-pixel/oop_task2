package com.ctrlzz14.durak.tournament;

import com.ctrlzz14.durak.bot.EvaluatingBotStrategy;
import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.GamePhase;
import com.ctrlzz14.durak.model.GameResult;
import com.ctrlzz14.durak.model.GameRules;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.move.Move;
import com.ctrlzz14.durak.rules.MoveValidator;
import com.ctrlzz14.durak.strategy.PlayerStrategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Запуск турнира компьютерных игроков на наборе зёрен.
 */
public final class TournamentRunner {

    private static final int MAX_TURNS = 10_000;

    private final GameRules rules;
    private final int playerCount;

    /**
     * Создаёт турнир.
     *
     * @param rules правила партии
     * @param playerCount число игроков
     */
    public TournamentRunner(GameRules rules, int playerCount) {
        this.rules = Objects.requireNonNull(rules, "Правила не должны быть null");
        if (playerCount < 2 || playerCount > 5) {
            throw new IllegalArgumentException("В турнире должно быть от 2 до 5 игроков");
        }
        this.playerCount = playerCount;
    }

    /**
     * Запускает партии последовательно.
     *
     * @param firstSeed первое зерно
     * @param games число партий
     * @return итоги партий
     */
    public List<GameOutcome> runSequential(long firstSeed, int games) {
        validateGames(games);
        return IntStream.range(0, games)
                .mapToObj(index -> play(firstSeed + index))
                .toList();
    }

    /**
     * Запускает партии параллельно.
     *
     * @param firstSeed первое зерно
     * @param games число партий
     * @return итоги партий в порядке зёрен
     */
    public List<GameOutcome> runParallel(long firstSeed, int games) {
        validateGames(games);
        return IntStream.range(0, games)
                .parallel()
                .mapToObj(index -> play(firstSeed + index))
                .toList();
    }

    /**
     * Играет одну партию.
     *
     * @param seed зерно
     * @return итог партии
     */
    public GameOutcome play(long seed) {
        List<String> names = IntStream.range(0, playerCount)
                .mapToObj(index -> "Бот " + (index + 1))
                .toList();
        GameEngine engine = GameEngine.start(rules, names, seed);
        Map<Player, PlayerStrategy> strategies = new LinkedHashMap<>();
        for (Player player : engine.state().players()) {
            strategies.put(player, new EvaluatingBotStrategy(player.name()));
        }
        MoveValidator validator = new MoveValidator(engine.state());
        int turns = 0;
        while (!engine.state().isGameOver() && turns++ < MAX_TURNS) {
            playTurn(engine, strategies, validator);
        }
        if (!engine.state().isGameOver()) {
            throw new IllegalStateException("Партия с зерном " + seed + " не завершилась за " + MAX_TURNS + " ходов");
        }
        GameResult result = engine.result().orElseThrow();
        return new GameOutcome(
                seed,
                result.winners().stream().map(Player::name).toList(),
                result.losers().stream().map(Player::name).toList(),
                result.reason(),
                engine.state().roundNumber(),
                engine.journal().size(),
                engine.moves().size());
    }

    private void playTurn(GameEngine engine, Map<Player, PlayerStrategy> strategies, MoveValidator validator) {
        GameState state = engine.state();
        if (state.phase() == GamePhase.ATTACK && state.isTransferAvailable()) {
            Player defender = state.defender();
            Move transfer = strategies.get(defender).chooseTransfer(state, validator).orElse(null);
            if (transfer != null) {
                engine.apply(transfer);
                return;
            }
        }
        Player current = state.phase() == GamePhase.DEFENSE ? state.defender() : state.attacker();
        engine.apply(strategies.get(current).chooseMove(state, validator));
    }

    private static void validateGames(int games) {
        if (games < 1) {
            throw new IllegalArgumentException("Число партий должно быть положительным");
        }
    }
}
