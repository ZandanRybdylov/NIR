package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.RoutingResult;

public interface RoutingAlgorithm {
    String name();

    RoutingResult findRoute(RoadGraph graph, RouteRequest request);
}
