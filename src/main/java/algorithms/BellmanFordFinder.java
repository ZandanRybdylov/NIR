package main.java.algorithms;

import main.java.graph.Graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BellmanFordFinder implements PathFinder {
    @Override
    public PathResult findPath(Graph graph, int start, int end) {
        long startTime = System.nanoTime();

        int vertexCount = graph.getVertexCount();
        double[] distances = new double[vertexCount];
        int[] previous = new int[vertexCount];

        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distances[start] = 0;

        for (int i = 0; i < vertexCount - 1; i++) {
            boolean updated = false;

            for (int u = 0; u < vertexCount; u++) {
                if (distances[u] == Double.POSITIVE_INFINITY) continue;

                for (Graph.Edge edge : graph.getEdges(u)) {
                    double newDist = distances[u] + edge.weight();
                    if (newDist < distances[edge.to()]) {
                        distances[edge.to()] = newDist;
                        previous[edge.to()] = u;
                        updated = true;
                    }
                }
            }

            if (!updated) break;
        }

        for (int u = 0; u < vertexCount; u++) {
            if (distances[u] == Double.POSITIVE_INFINITY) continue;

            for (Graph.Edge edge : graph.getEdges(u)) {
                if (distances[u] + edge.weight() < distances[edge.to()]) {
                    throw new IllegalArgumentException(
                            "Graph contains negative cycle reachable from start vertex"
                    );
                }
            }
        }

        List<Integer> path = reconstructPath(previous, start, end);
        long endTime = System.nanoTime();

        return new PathResult(path, distances[end], endTime - startTime);
    }

    @Override
    public String getAlgorithmName() {
        return "Bellman-Ford";
    }

    private List<Integer> reconstructPath(int[] previous, int start, int end) {
        List<Integer> path = new ArrayList<>();
        if (previous[end] == -1 && start != end) {
            return path;
        }

        for (int at = end; at != -1; at = previous[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }
}
