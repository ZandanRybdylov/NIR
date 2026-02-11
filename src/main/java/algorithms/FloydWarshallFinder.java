package main.java.algorithms;

import main.java.graph.Graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FloydWarshallFinder implements PathFinder {
    private double[][] distances;
    private int[][] next;
    private boolean computed = false;

    @Override
    public PathResult findPath(Graph graph, int start, int end) {
        long startTime = System.nanoTime();

        if (!computed) {
            computeAllPairs(graph);
        }

        if (distances[start][end] == Double.POSITIVE_INFINITY) {
            long endTime = System.nanoTime();
            return new PathResult(Collections.emptyList(),
                    Double.POSITIVE_INFINITY, endTime - startTime);
        }

        List<Integer> path = reconstructFloydWarshallPath(start, end);
        long endTime = System.nanoTime();

        return new PathResult(path, distances[start][end], endTime - startTime);
    }

    private void computeAllPairs(Graph graph) {
        int vertexCount = graph.getVertexCount();
        distances = new double[vertexCount][vertexCount];
        next = new int[vertexCount][vertexCount];

        for (int i = 0; i < vertexCount; i++) {
            Arrays.fill(distances[i], Double.POSITIVE_INFINITY);
            Arrays.fill(next[i], -1);
            distances[i][i] = 0;

            for (Graph.Edge edge : graph.getEdges(i)) {
                distances[i][edge.to()] = edge.weight();
                next[i][edge.to()] = edge.to();
            }
        }
        for (int k = 0; k < vertexCount; k++) {
            for (int i = 0; i < vertexCount; i++) {
                if (distances[i][k] == Double.POSITIVE_INFINITY) continue;

                for (int j = 0; j < vertexCount; j++) {
                    double newDist = distances[i][k] + distances[k][j];
                    if (newDist < distances[i][j]) {
                        distances[i][j] = newDist;
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        computed = true;
    }

    private List<Integer> reconstructFloydWarshallPath(int start, int end) {
        if (next[start][end] == -1) {
            return Collections.emptyList();
        }

        List<Integer> path = new ArrayList<>();
        path.add(start);

        while (start != end) {
            start = next[start][end];
            path.add(start);
        }

        return path;
    }

    @Override
    public String getAlgorithmName() {
        return "Floyd-Warshall";
    }
}