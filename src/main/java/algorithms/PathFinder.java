package main.java.algorithms;

import main.java.graph.Graph;

import java.util.List;

public interface PathFinder {
    PathResult findPath(Graph graph, int start, int end);
    String getAlgorithmName();

    record PathResult(List<Integer> path, double distance, long timeNanos) {
        public double getTimeMillis() {
            return timeNanos / 1_000_000.0;
        }
    }
}
