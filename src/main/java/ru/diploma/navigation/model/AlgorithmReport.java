package ru.diploma.navigation.model;

public record AlgorithmReport(
        String algorithmName,
        boolean pathFound,
        double routeCost,
        int routeVertices,
        double averageTimeMillis,
        Integer visitedVertices,
        Long relaxationCount
) {
}
