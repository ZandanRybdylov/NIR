package ru.diploma.navigation.service;

import ru.diploma.navigation.algorithm.RoutingAlgorithm;
import ru.diploma.navigation.model.AlgorithmReport;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RoutingResult;
import ru.diploma.navigation.model.Scenario;
import ru.diploma.navigation.model.ScenarioReport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class RouteComparisonService {
    private static final double EPSILON = 1e-9;

    public ScenarioReport compare(
            Scenario scenario,
            List<AlgorithmFactory> algorithms,
            BenchmarkMode mode,
            int warmupRuns,
            int measuredRuns
    ) {
        if (measuredRuns <= 0) {
            throw new IllegalArgumentException("Количество измеряемых запусков должно быть положительным.");
        }

        List<AlgorithmReport> reports = new ArrayList<>();

        for (AlgorithmFactory factory : algorithms) {
            RoutingAlgorithm reusableAlgorithm = mode == BenchmarkMode.REUSED_INSTANCE
                    ? factory.supplier().get()
                    : null;

            RoutingResult referenceResult = null;
            RoutingResult measuredSample = null;
            double totalTimeMillis = 0.0;

            for (int run = 0; run < warmupRuns + measuredRuns; run++) {
                RoutingAlgorithm algorithm = reusableAlgorithm != null
                        ? reusableAlgorithm
                        : factory.supplier().get();

                RoutingResult result = algorithm.findRoute(scenario.graph(), scenario.request());
                if (referenceResult == null) {
                    referenceResult = result;
                } else {
                    ensureStableResult(factory.displayName(), referenceResult.route(), result.route());
                }

                if (run >= warmupRuns) {
                    if (measuredSample == null) {
                        measuredSample = result;
                    }
                    totalTimeMillis += result.metrics().executionTimeMillis();
                }
            }

            RoutingResult reportResult = measuredSample != null ? measuredSample : referenceResult;
            if (reportResult == null) {
                throw new IllegalStateException("Не удалось получить результат работы алгоритма: " + factory.displayName());
            }

            reports.add(new AlgorithmReport(
                    factory.displayName(),
                    reportResult.pathFound(),
                    reportResult.route().totalCost(),
                    reportResult.route().vertexCount(),
                    totalTimeMillis / measuredRuns,
                    reportResult.metrics().visitedVertices(),
                    reportResult.metrics().relaxationCount()
            ));
        }

        ensureAlgorithmsAgree(reports);
        reports.sort(Comparator.comparingDouble(AlgorithmReport::averageTimeMillis));

        return new ScenarioReport(
                scenario.name(),
                scenario.description(),
                mode.displayName(),
                reports
        );
    }

    private void ensureStableResult(String algorithmName, Route reference, Route actual) {
        if (reference.found() != actual.found()) {
            throw new IllegalStateException("Алгоритм %s дает нестабильный результат по наличию маршрута."
                    .formatted(algorithmName));
        }

        if (reference.found() && Math.abs(reference.totalCost() - actual.totalCost()) > EPSILON) {
            throw new IllegalStateException("Алгоритм %s дает нестабильную стоимость маршрута.".formatted(algorithmName));
        }
    }

    private void ensureAlgorithmsAgree(List<AlgorithmReport> reports) {
        Double referenceCost = null;
        for (AlgorithmReport report : reports) {
            if (!report.pathFound()) {
                continue;
            }

            if (referenceCost == null) {
                referenceCost = report.routeCost();
                continue;
            }

            if (Math.abs(referenceCost - report.routeCost()) > EPSILON) {
                throw new IllegalStateException("Алгоритмы вернули маршруты разной стоимости.");
            }
        }
    }
}
