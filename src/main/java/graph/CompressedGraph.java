package main.java.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompressedGraph implements Graph {
    private final int vertexCount;
    private final Point[] positions;

    public CompressedGraph(int vertexCount) {
        this.vertexCount = vertexCount;
        this.positions = new Point[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            positions[i] = new Point(0, 0);
        }
    }

    @Override
    public int getVertexCount() {
        return vertexCount;
    }

    @Override
    public List<Edge> getEdges(int vertex) {
        return Collections.emptyList();
    }

    @Override
    public void setVertexPosition(int vertex, double x, double y) {
        if (vertex < 0 || vertex >= vertexCount) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
        positions[vertex] = new Point(x, y);
    }

    @Override
    public void addEdge(int from, int to, double weight, boolean bidirectional) {
        System.out.println("addEdge не реализован в CompressedGraph");
    }

    @Override
    public Point getVertexPosition(int vertex) {
        if (vertex < 0 || vertex >= vertexCount) {
            throw new IllegalArgumentException("Неверный индекс вершины: " + vertex);
        }
        return positions[vertex];
    }
}
