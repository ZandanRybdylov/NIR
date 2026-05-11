package ru.diploma.navigation.ui;

import ru.diploma.navigation.model.AlgorithmReport;
import ru.diploma.navigation.model.RoutingResult;
import ru.diploma.navigation.model.Scenario;
import ru.diploma.navigation.model.ScenarioReport;

public final class ConsoleReportPrinter {
    private ConsoleReportPrinter() {
    }

    public static void printHeader() {
        System.out.println("======================================================================");
        System.out.println("ПРОГРАММНАЯ МОДЕЛЬ НАВИГАЦИОННОЙ СИСТЕМЫ");
        System.out.println("Исследование и сравнение алгоритмов транспортной маршрутизации");
        System.out.println("======================================================================");
        System.out.println();
    }

    public static void printScenarioOverview(Scenario scenario, RoutingResult previewResult, String renderedMap) {
        System.out.println("----------------------------------------------------------------------");
        System.out.println("Сценарий: " + scenario.name());
        System.out.println(scenario.description());
        System.out.printf(
                "Маршрут: %d -> %d | стоимость %.2f | вершин в пути %d | алгоритм предпросмотра %s%n",
                scenario.request().startVertex(),
                scenario.request().targetVertex(),
                previewResult.route().totalCost(),
                previewResult.route().vertexCount(),
                previewResult.algorithmName()
        );
        if (!renderedMap.isBlank()) {
            System.out.println(renderedMap);
        }
    }

    public static void printScenarioReport(ScenarioReport report) {
        System.out.println(report.benchmarkMode() + ":");
        System.out.printf(
                "%-28s %-12s %-12s %-12s %-12s %-14s%n",
                "Алгоритм",
                "Стоимость",
                "Вершины",
                "Среднее мс",
                "Посещено",
                "Релаксации"
        );
        System.out.println("-------------------------------------------------------------------------------------------");

        for (AlgorithmReport row : report.reports()) {
            System.out.printf(
                    "%-28s %-12s %-12d %-12.4f %-12s %-14s%n",
                    row.algorithmName(),
                    row.pathFound() ? String.format("%.2f", row.routeCost()) : "нет пути",
                    row.routeVertices(),
                    row.averageTimeMillis(),
                    nullableNumber(row.visitedVertices()),
                    nullableNumber(row.relaxationCount())
            );
        }

        AlgorithmReport fastest = report.fastest();
        if (fastest != null) {
            System.out.println("Лучший по времени: " + fastest.algorithmName());
        }
        if ("Повторные запросы на одном экземпляре".equals(report.benchmarkMode())) {
            System.out.println(
                    "Примечание: для алгоритмов с предобработкой время относится к повторному запросу,"
                            + " а структурные метрики отражают объем предварительных вычислений."
            );
        }
        System.out.println();
    }

    private static String nullableNumber(Number value) {
        return value == null ? "-" : value.toString();
    }
}
