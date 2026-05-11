package ru.diploma.navigation.service;

import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingResult;

import java.util.LinkedHashMap;
import java.util.Map;

public final class NavigationSystem {
    private final RoadGraph graph;
    private final Map<String, AlgorithmFactory> algorithms = new LinkedHashMap<>();

    public NavigationSystem(RoadGraph graph) {
        this.graph = graph;
    }

    public void registerAlgorithm(AlgorithmFactory algorithmFactory) {
        algorithms.put(algorithmFactory.displayName(), algorithmFactory);
    }

    public RoutingResult buildRoute(String algorithmName, RouteRequest request) {
        AlgorithmFactory algorithmFactory = algorithms.get(algorithmName);
        if (algorithmFactory == null) {
            throw new IllegalArgumentException("Алгоритм не зарегистрирован: " + algorithmName);
        }
        return algorithmFactory.supplier().get().findRoute(graph, request);
    }
}
