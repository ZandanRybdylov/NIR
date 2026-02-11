package main.java.graph;

import java.util.List;

public interface Graph {
    // Основные методы
    int getVertexCount();
    List<Edge> getEdges(int vertex);

    // Методы для создания графа
    void setVertexPosition(int vertex, double x, double y);
    void addEdge(int from, int to, double weight, boolean bidirectional);

    // Метод для A*
    Point getVertexPosition(int vertex);

    record Edge(int to, double weight) {}
    record Point(double x, double y) {}
}