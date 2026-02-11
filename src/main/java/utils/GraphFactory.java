package main.java.utils;

import main.java.graph.AdjacencyListGraph;
import main.java.graph.Graph;

import java.util.Random;


public class GraphFactory {
    private static final Random RANDOM = new Random(42);

    public static Graph createGridGraph(int rows, int cols) {
        System.out.println("Создание графа сетки " + rows + "x" + cols + "...");

        int vertexCount = rows * cols;
        AdjacencyListGraph graph = new AdjacencyListGraph(vertexCount);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int vertexId = i * cols + j;
                graph.setVertexPosition(vertexId, j * 100.0, i * 100.0);
            }
        }

        int edgeCount = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int current = i * cols + j;

                if (j < cols - 1) {
                    int right = current + 1;
                    double weight = 100 + RANDOM.nextDouble() * 50;
                    graph.addEdge(current, right, weight, true);
                    edgeCount += 2; // Два направления
                }

                if (i < rows - 1) {
                    int down = current + cols;
                    double weight = 100 + RANDOM.nextDouble() * 50;
                    graph.addEdge(current, down, weight, true);
                    edgeCount += 2; // Два направления
                }
            }
        }

        System.out.println("Создано: " + vertexCount + " вершин, " + edgeCount + " ребер");
        return graph;
    }
}