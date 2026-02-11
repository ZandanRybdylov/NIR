package main.java.model;

import main.java.algorithms.PathFinder;
import main.java.graph.Graph;

import java.util.HashMap;
import java.util.Map;

public class NavigationSystem {
    private final Graph roadNetwork;
    private final Map<String, PathFinder> algorithms;
    private PathFinder currentAlgorithm;

    public NavigationSystem(Graph roadNetwork) {
        this.roadNetwork = roadNetwork;
        this.algorithms = new HashMap<>();
    }

    public void addAlgorithm(String name, PathFinder algorithm) {
        algorithms.put(name, algorithm);
        if (currentAlgorithm == null) {
            currentAlgorithm = algorithm;
        }
    }

    public void setCurrentAlgorithm(String name) {
        if (algorithms.containsKey(name)) {
            currentAlgorithm = algorithms.get(name);
        } else {
            throw new IllegalArgumentException("Алгоритм не найден: " + name);
        }
    }

    public PathFinder.PathResult findRoute(int start, int end) {
        if (currentAlgorithm == null) {
            throw new IllegalStateException("Алгоритм не выбран");
        }
        return currentAlgorithm.findPath(roadNetwork, start, end);
    }

    public Map<String, Double> compareAlgorithms(int start, int end) {
        Map<String, Double> results = new HashMap<>();

        for (Map.Entry<String, PathFinder> entry : algorithms.entrySet()) {
            long startTime = System.nanoTime();
            PathFinder.PathResult result = entry.getValue().findPath(roadNetwork, start, end);
            long endTime = System.nanoTime();

            if (!result.path().isEmpty()) {
                double timeMs = (endTime - startTime) / 1_000_000.0;
                results.put(entry.getKey(), timeMs);
                System.out.printf("%s: путь длиной %.2f, время %.2f мс\n",
                        entry.getKey(), result.distance(), timeMs);
            }
        }

        return results;
    }
}
