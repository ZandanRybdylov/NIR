package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadEdge;
import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingMetrics;
import ru.diploma.navigation.model.RoutingResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FloydWarshallAlgorithm implements RoutingAlgorithm {
    private static final double EPSILON = 1e-9;

    private RoadGraph cachedGraph;
    private double[][] distances;
    private int[][] next;

    @Override
    public String name() {
        return "Флойд-Уоршелл";
    }

    @Override
    public RoutingResult findRoute(RoadGraph graph, RouteRequest request) {
        validateRequest(graph, request);

        long startedAt = System.nanoTime();
        Integer visitedVertices = null;
        Long relaxationCount = null;

        if (graph != cachedGraph) {
            ComputationMetrics computationMetrics = computeAllPairs(graph);
            visitedVertices = computationMetrics.visitedVertices();
            relaxationCount = computationMetrics.relaxationCount();
        }

        Route route;
        double distance = distances[request.startVertex()][request.targetVertex()];
        if (Double.isInfinite(distance)) {
            route = Route.empty();
        } else {
            route = new Route(reconstructPath(request.startVertex(), request.targetVertex()), distance);
        }

        long elapsed = System.nanoTime() - startedAt;
        return new RoutingResult(
                name(),
                route,
                new RoutingMetrics(elapsed, visitedVertices, relaxationCount)
        );
    }

    private void validateRequest(RoadGraph graph, RouteRequest request) {
        int vertexCount = graph.vertexCount();
        if (request.startVertex() >= vertexCount || request.targetVertex() >= vertexCount) {
            throw new IllegalArgumentException(
                    "Индекс вершины выходит за границы графа: start=%d, target=%d, vertexCount=%d"
                            .formatted(request.startVertex(), request.targetVertex(), vertexCount)
            );
        }
    }

    private ComputationMetrics computeAllPairs(RoadGraph graph) {
        int vertexCount = graph.vertexCount();
        double[][] newDistances = new double[vertexCount][vertexCount];
        int[][] newNext = new int[vertexCount][vertexCount];
        long relaxationCount = 0;

        for (int i = 0; i < vertexCount; i++) {
            Arrays.fill(newDistances[i], Double.POSITIVE_INFINITY);
            Arrays.fill(newNext[i], -1);
            newDistances[i][i] = 0.0;

            for (RoadEdge edge : graph.edgesFrom(i)) {
                newDistances[i][edge.to()] = edge.weight();
                newNext[i][edge.to()] = edge.to();
                relaxationCount++;
            }
        }

        for (int k = 0; k < vertexCount; k++) {
            for (int i = 0; i < vertexCount; i++) {
                if (Double.isInfinite(newDistances[i][k])) {
                    continue;
                }

                for (int j = 0; j < vertexCount; j++) {
                    if (Double.isInfinite(newDistances[k][j])) {
                        continue;
                    }

                    relaxationCount++;
                    double candidate = newDistances[i][k] + newDistances[k][j];
                    if (candidate + EPSILON < newDistances[i][j]) {
                        newDistances[i][j] = candidate;
                        newNext[i][j] = newNext[i][k];
                    }
                }
            }
        }

        for (int i = 0; i < vertexCount; i++) {
            if (newDistances[i][i] < 0.0) {
                throw new IllegalStateException("В дорожном графе обнаружен отрицательный цикл.");
            }
        }

        cachedGraph = graph;
        distances = newDistances;
        next = newNext;
        return new ComputationMetrics(vertexCount, relaxationCount);
    }

    private List<Integer> reconstructPath(int start, int target) {
        if (next[start][target] == -1) {
            return List.of();
        }

        List<Integer> vertices = new ArrayList<>();
        int current = start;
        vertices.add(current);

        while (current != target) {
            current = next[current][target];
            if (current == -1) {
                return List.of();
            }
            vertices.add(current);
        }

        return vertices;
    }

    private record ComputationMetrics(int visitedVertices, long relaxationCount) {
    }
}
