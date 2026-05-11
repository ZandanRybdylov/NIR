package ru.diploma.navigation.algorithm;

import ru.diploma.navigation.graph.RoadGraph;
import ru.diploma.navigation.model.Coordinate;

public enum Heuristic {
    MANHATTAN("Манхэттенская") {
        @Override
        public double estimate(RoadGraph graph, int from, int to) {
            Coordinate source = graph.positionOf(from);
            Coordinate target = graph.positionOf(to);
            return Math.abs(source.x() - target.x()) + Math.abs(source.y() - target.y());
        }
    },
    EUCLIDEAN("Евклидова") {
        @Override
        public double estimate(RoadGraph graph, int from, int to) {
            Coordinate source = graph.positionOf(from);
            Coordinate target = graph.positionOf(to);
            int dx = source.x() - target.x();
            int dy = source.y() - target.y();
            return Math.sqrt(dx * dx + dy * dy);
        }
    },
    ZERO("Нулевая эвристика") {
        @Override
        public double estimate(RoadGraph graph, int from, int to) {
            return 0.0;
        }
    };

    private final String displayName;

    Heuristic(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public abstract double estimate(RoadGraph graph, int from, int to);
}
