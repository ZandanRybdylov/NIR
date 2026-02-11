package main.java.algorithms;

import main.java.graph.Graph;

import java.util.*;

public class DijkstraFinder implements PathFinder {
    @Override
    public PathResult findPath(Graph graph, int start, int end) {
        long startTime = System.nanoTime();

        int vertexCount = graph.getVertexCount();
        double[] distances = new double[vertexCount];
        int[] previous = new int[vertexCount];
        boolean[] visited = new boolean[vertexCount];

        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distances[start] = 0;

        PriorityQueue<Vertex> priorityQueue = new PriorityQueue<>(
                Comparator.comparingDouble(Vertex::distance)
        );
        priorityQueue.offer(new Vertex(start, 0));

        while (!priorityQueue.isEmpty()) {
            Vertex current = priorityQueue.poll();
            int u = current.index();

            if (visited[u]) continue;
            if (u == end) break;

            visited[u] = true;

            for (Graph.Edge edge : graph.getEdges(u)) {
                int v = edge.to();
                if (visited[v]) continue;

                double alt = distances[u] + edge.weight();
                if (alt < distances[v]) {
                    distances[v] = alt;
                    previous[v] = u;
                    priorityQueue.offer(new Vertex(v, alt));
                }
            }
        }

        List<Integer> path = reconstructPath(previous, start, end);
        long endTime = System.nanoTime();

        return new PathResult(path, distances[end], endTime - startTime);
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

    private record Vertex(int index, double distance) {}

    @Override
    public String getAlgorithmName() {
        return "Dijkstra";
    }
}
