package ru.diploma.navigation.model;

import java.util.Set;

public record GridMetadata(int rows, int cols, Set<Integer> blockedVertices, Set<Integer> slowVertices) {
    public GridMetadata {
        blockedVertices = Set.copyOf(blockedVertices);
        slowVertices = Set.copyOf(slowVertices);
    }

    public boolean isBlocked(int vertex) {
        return blockedVertices.contains(vertex);
    }

    public boolean isSlow(int vertex) {
        return slowVertices.contains(vertex);
    }
}
