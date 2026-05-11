package ru.diploma.navigation.graph;

public record RoadEdge(int to, double weight) {
    public RoadEdge {
        if (to < 0) {
            throw new IllegalArgumentException("Индекс вершины не может быть отрицательным.");
        }
        if (weight <= 0.0) {
            throw new IllegalArgumentException("Вес дорожного сегмента должен быть положительным.");
        }
    }
}
