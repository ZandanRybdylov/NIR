package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingMetrics;
import ru.diploma.navigation.model.RoutingResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

abstract class AbstractRoutingAlgorithm implements RoutingAlgorithm {
    protected void validateRequest(RoadGraph graph, RouteRequest request) {
        int vertexCount = graph.vertexCount();
        if (request.startVertex() >= vertexCount || request.targetVertex() >= vertexCount) {
            throw new IllegalArgumentException(
                    "Индекс вершины выходит за границы графа: start=%d, target=%d, vertexCount=%d"
                            .formatted(request.startVertex(), request.targetVertex(), vertexCount)
            );
        }
    }

    protected Route buildRoute(int[] previous, int start, int target, double totalCost) {
        if (Double.isInfinite(totalCost)) {
            return Route.empty();
        }

        List<Integer> vertices = new ArrayList<>();
        for (int current = target; current != -1; current = previous[current]) {
            vertices.add(current);
            if (current == start) {
                break;
            }
        }

        if (vertices.get(vertices.size() - 1) != start) {
            return Route.empty();
        }

        Collections.reverse(vertices);
        return new Route(vertices, totalCost);
    }

    protected RoutingResult result(
            String algorithmName,
            Route route,
            long startedAtNanos,
            Integer visitedVertices,
            Long relaxationCount
    ) {
        long elapsed = System.nanoTime() - startedAtNanos;
        return new RoutingResult(
                algorithmName,
                route,
                new RoutingMetrics(elapsed, visitedVertices, relaxationCount)
        );
    }
}
