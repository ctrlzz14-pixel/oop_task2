package com.ctrlzz14.durak.tournament;

import com.ctrlzz14.durak.model.EndReason;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Статистика турнира, вычисленная с помощью Stream API.
 *
 * @param games число партий
 * @param wins число побед каждого игрока
 * @param losses число поражений каждого игрока
 * @param winRates доля побед каждого игрока
 * @param averageRounds среднее число раундов
 * @param endings число партий по причинам завершения
 * @param outcomes все итоги партий
 */
public record TournamentStats(
        int games,
        Map<String, Long> wins,
        Map<String, Long> losses,
        Map<String, Double> winRates,
        double averageRounds,
        Map<EndReason, Long> endings,
        List<GameOutcome> outcomes
) {

    /**
     * Вычисляет статистику по итогам партий.
     *
     * @param outcomes итоги партий
     * @return статистика
     */
    public static TournamentStats from(List<GameOutcome> outcomes) {
        List<GameOutcome> games = List.copyOf(outcomes);
        List<String> names = games.stream()
                .flatMap(outcome -> Stream.concat(
                        outcome.winners().stream(),
                        outcome.losers().stream()))
                .distinct()
                .sorted()
                .toList();
        Map<String, Long> wins = emptyCounters(names);
        Map<String, Long> losses = emptyCounters(names);
        for (GameOutcome game : games) {
            game.winners().forEach(name -> wins.merge(name, 1L, Long::sum));
            game.losers().forEach(name -> losses.merge(name, 1L, Long::sum));
        }
        Map<String, Double> winRates = wins.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> games.isEmpty() ? 0.0 : (double) entry.getValue() / games.size(),
                        (first, second) -> first,
                        LinkedHashMap::new));
        double averageRounds = games.stream()
                .mapToInt(GameOutcome::rounds)
                .average()
                .orElse(0.0);
        Map<EndReason, Long> endings = games.stream()
                .collect(Collectors.groupingBy(GameOutcome::reason, LinkedHashMap::new, Collectors.counting()));
        return new TournamentStats(games.size(), wins, losses, winRates, averageRounds, endings, games);
    }

    /**
     * Формирует текстовый отчёт для консоли.
     *
     * @return отчёт
     */
    public String format() {
        StringBuilder report = new StringBuilder();
        report.append("Турнир: партий ").append(games)
                .append(", среднее число раундов ")
                .append(String.format(Locale.ROOT, "%.1f", averageRounds))
                .append(System.lineSeparator());
        wins.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> {
                    long playerWins = entry.getValue();
                    long playerLosses = losses.getOrDefault(entry.getKey(), 0L);
                    double rate = winRates.getOrDefault(entry.getKey(), 0.0);
                    report.append("  ").append(entry.getKey())
                            .append(": побед ").append(playerWins)
                            .append(", поражений ").append(playerLosses)
                            .append(", доля побед ")
                            .append(String.format(Locale.ROOT, "%.1f%%", rate * 100))
                            .append(System.lineSeparator());
                });
        report.append("Причины завершения: ");
        String reasons = endings.entrySet().stream()
                .map(entry -> endReasonName(entry.getKey()) + " — " + entry.getValue())
                .collect(Collectors.joining(", "));
        report.append(reasons.isEmpty() ? "нет партий" : reasons);
        return report.toString();
    }

    private static Map<String, Long> emptyCounters(List<String> names) {
        Map<String, Long> counters = new LinkedHashMap<>();
        names.forEach(name -> counters.put(name, 0L));
        return counters;
    }

    private static String endReasonName(EndReason reason) {
        return switch (reason) {
            case PLAYER_FINISHED -> "вышел игрок";
            case STALEMATE -> "тупик";
        };
    }
}
