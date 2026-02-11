package main.java.utils;

import main.java.algorithms.PathFinder;
import main.java.graph.Graph;
import java.util.List;

public class CountingPathFinder implements PathFinder {
    private final PathFinder wrappedFinder;
    private int visitedVertices = 0;

    public CountingPathFinder(PathFinder finder) {
        this.wrappedFinder = finder;
    }

    @Override
    public PathResult findPath(Graph graph, int start, int end) {
        visitedVertices = 0;

        CountingGraph countingGraph = new CountingGraph(graph);

        PathResult result = wrappedFinder.findPath(countingGraph, start, end);
        visitedVertices = countingGraph.getVisitCount();

        return result;
    }

    @Override
    public String getAlgorithmName() {
        return wrappedFinder.getAlgorithmName();
    }

    public int getVisitedVertices() {
        return visitedVertices;
    }

    public void resetCounter() {
        visitedVertices = 0;
    }

    /**
     * Внутренний класс для подсчета посещений вершин
     */
    private static class CountingGraph implements Graph {
        private final Graph wrappedGraph;
        private int visitCount = 0;

        public CountingGraph(Graph graph) {
            this.wrappedGraph = graph;
        }

        @Override
        public int getVertexCount() {
            return wrappedGraph.getVertexCount();
        }

        @Override
        public List<Edge> getEdges(int vertex) {
            visitCount++;
            return wrappedGraph.getEdges(vertex);
        }

        @Override
        public void setVertexPosition(int vertex, double x, double y) {
            wrappedGraph.setVertexPosition(vertex, x, y);
        }

        @Override
        public void addEdge(int from, int to, double weight, boolean bidirectional) {
            wrappedGraph.addEdge(from, to, weight, bidirectional);
        }

        @Override
        public Point getVertexPosition(int vertex) {
            return wrappedGraph.getVertexPosition(vertex);
        }

        public int getVisitCount() {
            return visitCount;
        }
    }
}
