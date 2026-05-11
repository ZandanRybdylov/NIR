package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadEdge;
import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingResult;

import java.util.Arrays;

public final class BellmanFordAlgorithm extends AbstractRoutingAlgorithm {
    @Override
    public String name() {
        return "Беллман-Форд";
    }

    @Override
    public RoutingResult findRoute(RoadGraph graph, RouteRequest request) {
        validateRequest(graph, request);

        long startedAt = System.nanoTime();
        int vertexCount = graph.vertexCount();
        double[] distances = new double[vertexCount];
        int[] previous = new int[vertexCount];
        int visitedVertices = 0;
        long relaxationCount = 0;

        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distances[request.startVertex()] = 0.0;

        for (int iteration = 0; iteration < vertexCount - 1; iteration++) {
            boolean updated = false;

            for (int from = 0; from < vertexCount; from++) {
                if (Double.isInfinite(distances[from])) {
                    continue;
                }

                visitedVertices++;
                for (RoadEdge edge : graph.edgesFrom(from)) {
                    relaxationCount++;
                    double candidate = distances[from] + edge.weight();
                    if (candidate < distances[edge.to()]) {
                        distances[edge.to()] = candidate;
                        previous[edge.to()] = from;
                        updated = true;
                    }
                }
            }

            if (!updated) {
                break;
            }
        }

        for (int from = 0; from < vertexCount; from++) {
            if (Double.isInfinite(distances[from])) {
                continue;
            }

            for (RoadEdge edge : graph.edgesFrom(from)) {
                if (distances[from] + edge.weight() < distances[edge.to()]) {
                    throw new IllegalStateException("В дорожном графе обнаружен отрицательный цикл.");
                }
            }
        }

        Route route = buildRoute(
                previous,
                request.startVertex(),
                request.targetVertex(),
                distances[request.targetVertex()]
        );
        return result(name(), route, startedAt, visitedVertices, relaxationCount);
    }
}
