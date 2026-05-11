package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadEdge;
import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingResult;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public final class DijkstraAlgorithm extends AbstractRoutingAlgorithm {
    @Override
    public String name() {
        return "Дейкстра";
    }

    @Override
    public RoutingResult findRoute(RoadGraph graph, RouteRequest request) {
        validateRequest(graph, request);

        long startedAt = System.nanoTime();
        int vertexCount = graph.vertexCount();
        double[] distances = new double[vertexCount];
        int[] previous = new int[vertexCount];
        boolean[] settled = new boolean[vertexCount];
        int visitedVertices = 0;
        long relaxationCount = 0;

        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distances[request.startVertex()] = 0.0;

        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingDouble(State::priority));
        queue.offer(new State(request.startVertex(), 0.0));

        while (!queue.isEmpty()) {
            State current = queue.poll();
            int vertex = current.vertex();

            if (settled[vertex]) {
                continue;
            }

            settled[vertex] = true;
            visitedVertices++;

            if (vertex == request.targetVertex()) {
                break;
            }

            for (RoadEdge edge : graph.edgesFrom(vertex)) {
                relaxationCount++;
                if (settled[edge.to()]) {
                    continue;
                }

                double candidate = distances[vertex] + edge.weight();
                if (candidate < distances[edge.to()]) {
                    distances[edge.to()] = candidate;
                    previous[edge.to()] = vertex;
                    queue.offer(new State(edge.to(), candidate));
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

    private record State(int vertex, double priority) {
    }
}
