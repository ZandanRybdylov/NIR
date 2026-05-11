package ru.diploma.navigation.graph;

import ru.diploma.navigation.model.Coordinate;

import java.util.ArrayList;
import java.util.List;

public final class AdjacencyListRoadGraph implements RoadGraph {
    private final List<List<RoadEdge>> adjacencyList;
    private final List<Coordinate> positions;

    public AdjacencyListRoadGraph(int vertexCount) {
        if (vertexCount <= 0) {
            throw new IllegalArgumentException("Количество вершин должно быть положительным.");
        }

        adjacencyList = new ArrayList<>(vertexCount);
        positions = new ArrayList<>(vertexCount);
        for (int vertex = 0; vertex < vertexCount; vertex++) {
            adjacencyList.add(new ArrayList<>());
            positions.add(new Coordinate(0, 0));
        }
    }

    public void setPosition(int vertex, Coordinate coordinate) {
        validateVertex(vertex);
        positions.set(vertex, coordinate);
    }

    public void addDirectedEdge(int from, int to, double weight) {
        validateVertex(from);
        validateVertex(to);
        adjacencyList.get(from).add(new RoadEdge(to, weight));
    }

    public void addUndirectedEdge(int first, int second, double weight) {
        addDirectedEdge(first, second, weight);
        addDirectedEdge(second, first, weight);
    }

    @Override
    public int vertexCount() {
        return adjacencyList.size();
    }

    @Override
    public List<RoadEdge> edgesFrom(int vertex) {
        validateVertex(vertex);
        return List.copyOf(adjacencyList.get(vertex));
    }

    @Override
    public Coordinate positionOf(int vertex) {
        validateVertex(vertex);
        return positions.get(vertex);
    }

    private void validateVertex(int vertex) {
        if (vertex < 0 || vertex >= adjacencyList.size()) {
            throw new IllegalArgumentException("Некорректный индекс вершины: " + vertex);
        }
    }
}
