package ru.diploma.navigation.model;

import ru.diploma.navigation.graph.RoadGraph;

public record Scenario(
        String name,
        String description,
        RoadGraph graph,
        RouteRequest request,
        GridMetadata gridMetadata
) {
}
