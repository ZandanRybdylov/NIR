package ru.diploma.navigation.model;

public record RouteRequest(int startVertex, int targetVertex) {
    public RouteRequest {
        if (startVertex < 0 || targetVertex < 0) {
            throw new IllegalArgumentException("Индексы вершин не могут быть отрицательными.");
        }
    }
}
