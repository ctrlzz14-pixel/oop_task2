package com.ctrlzz14.durak.tournament;

import com.ctrlzz14.durak.model.EndReason;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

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
        Map<String, Long> wins = games.stream()
                .flatMap(outcome -> outcome.winners().stream())
                .collect(Collectors.groupingBy(name -> name, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> losses = games.stream()
                .flatMap(outcome -> outcome.losers().stream())
                .collect(Collectors.groupingBy(name -> name, LinkedHashMap::new, Collectors.counting()));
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

    private static String endReasonName(EndReason reason) {
        return switch (reason) {
            case PLAYER_FINISHED -> "вышел игрок";
            case STALEMATE -> "тупик";
        };
    }
}
