package com.ctrlzz14.durak;

import com.ctrlzz14.durak.bot.SimpleBotStrategy;
import com.ctrlzz14.durak.cli.ConsoleEncoding;
import com.ctrlzz14.durak.cli.ConsoleGame;
import com.ctrlzz14.durak.cli.ConsoleIO;
import com.ctrlzz14.durak.cli.ConsoleInput;
import com.ctrlzz14.durak.cli.EventFormatter;
import com.ctrlzz14.durak.cli.GameOptions;
import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.GameRules;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.persistence.GameRecord;
import com.ctrlzz14.durak.persistence.GameRecordIO;
import com.ctrlzz14.durak.persistence.GameReplay;
import com.ctrlzz14.durak.persistence.MoveData;
import com.ctrlzz14.durak.persistence.MoveJournalData;
import com.ctrlzz14.durak.persistence.SnapshotMapper;
import com.ctrlzz14.durak.strategy.HumanStrategy;
import com.ctrlzz14.durak.strategy.PlayerStrategy;
import com.ctrlzz14.durak.tournament.GameOutcome;
import com.ctrlzz14.durak.tournament.TournamentRunner;
import com.ctrlzz14.durak.tournament.TournamentStats;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Точка входа консольного приложения «Переводной дурак».
 *
 * <p>Приложение запускает партию по правилам, заданным параметрами командной
 * строки. Первый игрок играет за клавиатуру, остальные — компьютерные
 * соперники.</p>
 */
public final class Main {

    private Main() {
    }

    /**
     * Запускает партию.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        ConsoleEncoding.prepareConsole();
        Runtime.getRuntime().addShutdownHook(new Thread(ConsoleEncoding::restoreConsole, "console-restore"));
        PrintStream out = new PrintStream(System.out, true, ConsoleEncoding.outputCharset());
        PrintStream err = new PrintStream(System.err, true, ConsoleEncoding.outputCharset());

        if (args.length > 0 && (args[0].equals("--help") || args[0].equals("-h"))) {
            out.println(GameOptions.usage(GameOptions.parse(new String[0])));
            return;
        }

        GameOptions options;
        try {
            options = GameOptions.parse(args);
        } catch (IllegalArgumentException e) {
            err.println("Ошибка разбора параметров: " + e.getMessage());
            err.println(GameOptions.usage(GameOptions.parse(new String[0])));
            System.exit(1);
            return;
        }

        try {
            if (options.replayPath() != null) {
                replay(Path.of(options.replayPath()), out);
                return;
            }
            if (options.tournamentGames() > 0) {
                runTournament(options, out);
                return;
            }

            GameRules rules = GameRules.builder()
                    .trumpMode(options.trumpMode())
                    .build();
            GameRecord loaded = null;
            GameEngine engine;
            if (options.loadPath() != null) {
                loaded = GameRecordIO.read(Path.of(options.loadPath()));
                engine = SnapshotMapper.toEngine(loaded.state());
            } else {
                engine = GameEngine.start(rules, options.playerNames(), options.seed());
            }

            ConsoleIO io = new ConsoleIO(new BufferedReader(ConsoleInput.system()), out);

            Map<Player, PlayerStrategy> strategies = new LinkedHashMap<>();
            List<Player> players = engine.state().players();
            for (int i = 0; i < players.size(); i++) {
                Player player = players.get(i);
                if (i < options.humanCount()) {
                    strategies.put(player, new HumanStrategy(io, player.name()));
                } else {
                    strategies.put(player, new SimpleBotStrategy(player.name()));
                }
            }

            new ConsoleGame(engine, strategies, io).run();
            if (options.savePath() != null && engine.state().isGameOver()) {
                GameRecordIO.write(mergeRecord(loaded, engine), Path.of(options.savePath()));
                out.println("Партия сохранена: " + options.savePath());
            }
        } catch (IOException e) {
            err.println("Ошибка файла: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void runTournament(GameOptions options, PrintStream out) {
        GameRules rules = GameRules.builder()
                .trumpMode(options.trumpMode())
                .build();
        TournamentRunner runner = new TournamentRunner(rules, options.playerCount());
        List<GameOutcome> outcomes = options.parallel()
                ? runner.runParallel(options.seed(), options.tournamentGames())
                : runner.runSequential(options.seed(), options.tournamentGames());
        out.println(TournamentStats.from(outcomes).format());
    }

    private static void replay(Path path, PrintStream out) throws IOException {
        GameRecord record = GameRecordIO.read(path);
        GameEngine engine = GameReplay.replay(record);
        EventFormatter formatter = new EventFormatter();
        engine.journal().events().forEach(event -> out.println(formatter.format(event)));
        out.println("Воспроизведение завершено. Ходов: " + engine.moves().size()
                + ", событий: " + engine.journal().size() + ".");
        engine.result().ifPresent(result -> out.println("Победил(и): "
                + result.winners().stream().map(Player::name).toList()));
    }

    private static GameRecord mergeRecord(GameRecord loaded, GameEngine engine) {
        GameRecord current = SnapshotMapper.toRecord(engine);
        if (loaded == null) {
            return current;
        }
        List<MoveData> moves = SnapshotMapper.concatMoves(
                loaded.journal().moves(), current.journal().moves());
        MoveJournalData journal = new MoveJournalData(
                current.journal().seed(),
                current.journal().rules(),
                current.journal().playerNames(),
                moves);
        return new GameRecord(current.state(), journal);
    }
}
