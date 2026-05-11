package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadEdge;
import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingResult;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public final class AStarAlgorithm extends AbstractRoutingAlgorithm {
    private final Heuristic heuristic;

    public AStarAlgorithm(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    @Override
    public String name() {
        return "A* (%s)".formatted(heuristic.displayName());
    }

    @Override
    public RoutingResult findRoute(RoadGraph graph, RouteRequest request) {
        validateRequest(graph, request);

        long startedAt = System.nanoTime();
        int vertexCount = graph.vertexCount();
        double[] gScore = new double[vertexCount];
        double[] fScore = new double[vertexCount];
        int[] previous = new int[vertexCount];
        boolean[] closed = new boolean[vertexCount];
        int visitedVertices = 0;
        long relaxationCount = 0;

        Arrays.fill(gScore, Double.POSITIVE_INFINITY);
        Arrays.fill(fScore, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);

        int start = request.startVertex();
        int target = request.targetVertex();
        gScore[start] = 0.0;
        fScore[start] = heuristic.estimate(graph, start, target);

        PriorityQueue<State> openSet = new PriorityQueue<>(Comparator.comparingDouble(State::priority));
        openSet.offer(new State(start, fScore[start]));

        while (!openSet.isEmpty()) {
            State current = openSet.poll();
            int vertex = current.vertex();

            if (closed[vertex]) {
                continue;
            }

            closed[vertex] = true;
            visitedVertices++;

            if (vertex == target) {
                break;
            }

            for (RoadEdge edge : graph.edgesFrom(vertex)) {
                relaxationCount++;
                if (closed[edge.to()]) {
                    continue;
                }

                double tentativeGScore = gScore[vertex] + edge.weight();
                if (tentativeGScore < gScore[edge.to()]) {
                    gScore[edge.to()] = tentativeGScore;
                    previous[edge.to()] = vertex;
                    fScore[edge.to()] = tentativeGScore + heuristic.estimate(graph, edge.to(), target);
                    openSet.offer(new State(edge.to(), fScore[edge.to()]));
                }
            }
        }

        Route route = buildRoute(previous, start, target, gScore[target]);
        return result(name(), route, startedAt, visitedVertices, relaxationCount);
    }

    private record State(int vertex, double priority) {
    }
}
