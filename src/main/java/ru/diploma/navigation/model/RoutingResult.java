package ru.diploma.navigation.model;

public record RoutingResult(String algorithmName, Route route, RoutingMetrics metrics) {
    public boolean pathFound() {
        return route.found();
    }
}
