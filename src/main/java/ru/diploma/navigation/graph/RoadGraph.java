package ru.diploma.navigation.graph;

import ru.diploma.navigation.model.Coordinate;

import java.util.List;

public interface RoadGraph {
    int vertexCount();

    List<RoadEdge> edgesFrom(int vertex);

    Coordinate positionOf(int vertex);
}
