package main.java.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdjacencyListGraph implements Graph {
    private final List<List<Edge>> adjacencyList;
    private final List<Point> vertexPositions;

    public AdjacencyListGraph(int vertexCount) {
        this.adjacencyList = new ArrayList<>(vertexCount);
        this.vertexPositions = new ArrayList<>(vertexCount);

        for (int i = 0; i < vertexCount; i++) {
            adjacencyList.add(new ArrayList<>());
            vertexPositions.add(new Point(0, 0));
        }
    }

    @Override
    public int getVertexCount() {
        return adjacencyList.size();
    }

    @Override
    public List<Edge> getEdges(int vertex) {
        if (vertex < 0 || vertex >= adjacencyList.size()) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
        return Collections.unmodifiableList(adjacencyList.get(vertex));
    }

    @Override
    public void setVertexPosition(int vertex, double x, double y) {
        if (vertex < 0 || vertex >= vertexPositions.size()) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
        vertexPositions.set(vertex, new Point(x, y));
    }

    @Override
    public void addEdge(int from, int to, double weight, boolean bidirectional) {
        validateVertex(from);
        validateVertex(to);

        adjacencyList.get(from).add(new Edge(to, weight));

        if (bidirectional) {
            adjacencyList.get(to).add(new Edge(from, weight));
        }
    }

    @Override
    public Point getVertexPosition(int vertex) {
        if (vertex < 0 || vertex >= vertexPositions.size()) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
        return vertexPositions.get(vertex);
    }

    private void validateVertex(int vertex) {
        if (vertex < 0 || vertex >= adjacencyList.size()) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
    }

    public void printGraphInfo() {
        System.out.println("Граф: " + adjacencyList.size() + " вершин");
        int totalEdges = 0;
        for (List<Edge> edges : adjacencyList) {
            totalEdges += edges.size();
        }
        System.out.println("Всего ребер: " + totalEdges);
    }
}