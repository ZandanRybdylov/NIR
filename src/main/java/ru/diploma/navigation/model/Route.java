package ru.diploma.navigation.model;

import java.util.List;

public record Route(List<Integer> vertices, double totalCost) {
    public Route {
        vertices = List.copyOf(vertices);
    }

    public static Route empty() {
        return new Route(List.of(), Double.POSITIVE_INFINITY);
    }

    public boolean found() {
        return !vertices.isEmpty();
    }

    public int vertexCount() {
        return vertices.size();
    }
}
