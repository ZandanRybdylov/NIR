package main.java.algorithms;

import main.java.graph.Graph;

import java.util.*;

public class AStarFinder implements PathFinder {
    private final Heuristic heuristic;

    public interface Heuristic {
        double estimate(Graph graph, int from, int to);
    }

    public static class EuclideanHeuristic implements Heuristic {
        @Override
        public double estimate(Graph graph, int from, int to) {
            Graph.Point p1 = graph.getVertexPosition(from);
            Graph.Point p2 = graph.getVertexPosition(to);
            double dx = p1.x() - p2.x();
            double dy = p1.y() - p2.y();
            return Math.sqrt(dx * dx + dy * dy);
        }
    }

    public static class ManhattanHeuristic implements Heuristic {
        @Override
        public double estimate(Graph graph, int from, int to) {
            Graph.Point p1 = graph.getVertexPosition(from);
            Graph.Point p2 = graph.getVertexPosition(to);
            return Math.abs(p1.x() - p2.x()) + Math.abs(p1.y() - p2.y());
        }
    }

    public static class DiagonalHeuristic implements Heuristic {
        @Override
        public double estimate(Graph graph, int from, int to) {
            Graph.Point p1 = graph.getVertexPosition(from);
            Graph.Point p2 = graph.getVertexPosition(to);
            double dx = Math.abs(p1.x() - p2.x());
            double dy = Math.abs(p1.y() - p2.y());
            return Math.max(dx, dy);
        }
    }

    public static class ZeroHeuristic implements Heuristic {
        @Override
        public double estimate(Graph graph, int from, int to) {
            return 0;
        }
    }

    public AStarFinder(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    @Override
    public PathResult findPath(Graph graph, int start, int end) {
        long startTime = System.nanoTime();

        int vertexCount = graph.getVertexCount();
        double[] gScore = new double[vertexCount];
        double[] fScore = new double[vertexCount];
        int[] cameFrom = new int[vertexCount];

        Arrays.fill(gScore, Double.POSITIVE_INFINITY);
        Arrays.fill(fScore, Double.POSITIVE_INFINITY);
        Arrays.fill(cameFrom, -1);

        gScore[start] = 0;
        fScore[start] = heuristic.estimate(graph, start, end);

        PriorityQueue<AStarNode> openSet = new PriorityQueue<>(
                Comparator.comparingDouble(AStarNode::fScore)
        );
        openSet.offer(new AStarNode(start, fScore[start]));

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.poll();
            int currentVertex = current.vertex();

            if (currentVertex == end) {
                List<Integer> path = reconstructPath(cameFrom, start, end);
                long endTime = System.nanoTime();
                return new PathResult(path, gScore[end], endTime - startTime);
            }

            for (Graph.Edge edge : graph.getEdges(currentVertex)) {
                int neighbor = edge.to();
                double tentativeGScore = gScore[currentVertex] + edge.weight();

                if (tentativeGScore < gScore[neighbor]) {
                    cameFrom[neighbor] = currentVertex;
                    gScore[neighbor] = tentativeGScore;
                    fScore[neighbor] = tentativeGScore +
                            heuristic.estimate(graph, neighbor, end);
                    openSet.offer(new AStarNode(neighbor, fScore[neighbor]));
                }
            }
        }

        long endTime = System.nanoTime();
        return new PathResult(Collections.emptyList(),
                Double.POSITIVE_INFINITY, endTime - startTime);
    }

    private record AStarNode(int vertex, double fScore) {}

    @Override
    public String getAlgorithmName() {
        return "A* [" + heuristic.getClass().getSimpleName() + "]";
    }

    private List<Integer> reconstructPath(int[] previous, int start, int end) {
        List<Integer> path = new ArrayList<>();
        if (previous[end] == -1 && start != end) {
            return path; // Путь не найден
        }

        for (int at = end; at != -1; at = previous[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }
}