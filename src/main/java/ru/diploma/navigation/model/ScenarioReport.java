package ru.diploma.navigation.model;

import java.util.Comparator;
import java.util.List;

public record ScenarioReport(
        String scenarioName,
        String description,
        String benchmarkMode,
        List<AlgorithmReport> reports
) {
    public ScenarioReport {
        reports = List.copyOf(reports);
    }

    public AlgorithmReport fastest() {
        return reports.stream()
                .filter(AlgorithmReport::pathFound)
                .min(Comparator.comparingDouble(AlgorithmReport::averageTimeMillis))
                .orElse(null);
    }
}
