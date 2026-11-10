package com.ctrlzz14.durak.support;

import com.ctrlzz14.durak.bot.EvaluatingBotStrategy;
import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.GamePhase;
import com.ctrlzz14.durak.model.GameRules;
import com.ctrlzz14.durak.model.GameState;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.move.Move;
import com.ctrlzz14.durak.rules.MoveValidator;
import com.ctrlzz14.durak.strategy.PlayerStrategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Вспомогательный запуск полностью компьютерной партии в тестах.
 */
public final class BotGames {

    private BotGames() {
    }

    /**
     * Играет партию компьютерными стратегиями.
     *
     * @param playerCount число игроков
     * @param seed зерно
     * @return завершённый движок
     */
    public static GameEngine play(int playerCount, long seed) {
        List<String> names = IntStream.range(0, playerCount)
                .mapToObj(index -> "Бот " + (index + 1))
                .toList();
        GameEngine engine = GameEngine.start(GameRules.standard(), names, seed);
        Map<Player, PlayerStrategy> strategies = new LinkedHashMap<>();
        for (Player player : engine.state().players()) {
            strategies.put(player, new EvaluatingBotStrategy(player.name()));
        }
        MoveValidator validator = new MoveValidator(engine.state());
        int guard = 0;
        while (!engine.state().isGameOver() && guard++ < 10_000) {
            playTurn(engine, strategies, validator);
        }
        if (!engine.state().isGameOver()) {
            throw new IllegalStateException("Партия не завершилась: seed=" + seed);
        }
        return engine;
    }

    private static void playTurn(GameEngine engine, Map<Player, PlayerStrategy> strategies, MoveValidator validator) {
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
}
