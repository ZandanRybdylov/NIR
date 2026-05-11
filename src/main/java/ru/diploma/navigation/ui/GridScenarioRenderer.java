package ru.diploma.navigation.ui;

import ru.diploma.navigation.model.GridMetadata;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.Scenario;

import java.util.HashSet;
import java.util.Set;

public final class GridScenarioRenderer {
    public String render(Scenario scenario, Route route) {
        GridMetadata metadata = scenario.gridMetadata();
        if (metadata.rows() > 18 || metadata.cols() > 18) {
            return "";
        }

        char[][] canvas = new char[metadata.rows()][metadata.cols()];
        for (int row = 0; row < metadata.rows(); row++) {
            for (int col = 0; col < metadata.cols(); col++) {
                int vertex = row * metadata.cols() + col;
                if (metadata.isBlocked(vertex)) {
                    canvas[row][col] = '#';
                } else if (metadata.isSlow(vertex)) {
                    canvas[row][col] = '~';
                } else {
                    canvas[row][col] = '.';
                }
            }
        }

        Set<Integer> routeVertices = new HashSet<>(route.vertices());
        for (int vertex : routeVertices) {
            int row = vertex / metadata.cols();
            int col = vertex % metadata.cols();
            if (canvas[row][col] != '#') {
                canvas[row][col] = '*';
            }
        }

        int start = scenario.request().startVertex();
        int target = scenario.request().targetVertex();
        canvas[start / metadata.cols()][start % metadata.cols()] = 'S';
        canvas[target / metadata.cols()][target % metadata.cols()] = 'T';

        StringBuilder builder = new StringBuilder();
        builder.append("Карта: S - старт, T - финиш, * - маршрут, # - перекрытие, ~ - затор%n"
                .formatted());
        for (int row = 0; row < metadata.rows(); row++) {
            for (int col = 0; col < metadata.cols(); col++) {
                builder.append(canvas[row][col]).append(' ');
            }
            builder.append(System.lineSeparator());
        }

        return builder.toString();
    }
}
