package ru.diploma.navigation.model;

public record RoutingMetrics(long executionTimeNanos, Integer visitedVertices, Long relaxationCount) {
    public double executionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }
}
