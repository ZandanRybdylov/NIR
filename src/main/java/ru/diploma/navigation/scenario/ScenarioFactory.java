package ru.diploma.navigation.scenario;

import ru.diploma.navigation.graph.AdjacencyListRoadGraph;
import ru.diploma.navigation.model.Coordinate;
import ru.diploma.navigation.model.GridMetadata;
import ru.diploma.navigation.model.RouteRequest;
import ru.diploma.navigation.model.Scenario;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ScenarioFactory {
    private static final double BASE_WEIGHT = 1.0;
    private static final double CONGESTION_MULTIPLIER = 2.6;

    private ScenarioFactory() {
    }

    public static List<Scenario> createDefaultScenarios() {
        return List.of(
                createUniformCityScenario(),
                createRushHourScenario(),
                createBlockedDistrictScenario(),
                createCombinedScenario()
        );
    }

    private static Scenario createUniformCityScenario() {
        return createGridScenario(
                "Равномерная городская сеть",
                "Базовая прямоугольная дорожная сеть без перекрытий и заторов.",
                10,
                10,
                Set.of(),
                Set.of(),
                vertex(10, 0, 0),
                vertex(10, 9, 9)
        );
    }

    private static Scenario createRushHourScenario() {
        int rows = 12;
        int cols = 12;
        Set<Integer> slowVertices = rectangle(rows, cols, 4, 7, 4, 7);
        return createGridScenario(
                "Час пик в центре",
                "Центральные кварталы перегружены, поэтому кратчайший по времени маршрут уходит с центра.",
                rows,
                cols,
                Set.of(),
                slowVertices,
                vertex(cols, 0, 0),
                vertex(cols, rows - 1, cols - 1)
        );
    }

    private static Scenario createBlockedDistrictScenario() {
        int rows = 12;
        int cols = 12;
        Set<Integer> blockedVertices = new LinkedHashSet<>(rectangle(rows, cols, 4, 7, 4, 7));
        blockedVertices.remove(vertex(cols, 5, 4));
        blockedVertices.remove(vertex(cols, 6, 7));

        return createGridScenario(
                "Аварийное перекрытие квартала",
                "Часть центрального района перекрыта, маршрут строится через узкие обходные коридоры.",
                rows,
                cols,
                blockedVertices,
                Set.of(),
                vertex(cols, 0, 0),
                vertex(cols, rows - 1, cols - 1)
        );
    }

    private static Scenario createCombinedScenario() {
        int rows = 14;
        int cols = 14;
        Set<Integer> blockedVertices = new LinkedHashSet<>(rectangle(rows, cols, 3, 10, 6, 6));
        blockedVertices.remove(vertex(cols, 5, 6));
        blockedVertices.remove(vertex(cols, 9, 6));

        Set<Integer> slowVertices = new LinkedHashSet<>(rectangle(rows, cols, 7, 10, 8, 11));
        slowVertices.addAll(rectangle(rows, cols, 1, 3, 2, 5));

        return createGridScenario(
                "Комбинированная дорожная обстановка",
                "Сценарий сочетает перекрытия и зоны высокой загрузки, имитируя реальную городскую сеть.",
                rows,
                cols,
                blockedVertices,
                slowVertices,
                vertex(cols, 0, 1),
                vertex(cols, rows - 1, cols - 2)
        );
    }

    private static Scenario createGridScenario(
            String name,
            String description,
            int rows,
            int cols,
            Set<Integer> blockedVertices,
            Set<Integer> slowVertices,
            int startVertex,
            int targetVertex
    ) {
        AdjacencyListRoadGraph graph = new AdjacencyListRoadGraph(rows * cols);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                graph.setPosition(vertex(cols, row, col), new Coordinate(col, row));
            }
        }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int current = vertex(cols, row, col);
                if (blockedVertices.contains(current)) {
                    continue;
                }

                if (col + 1 < cols) {
                    int right = vertex(cols, row, col + 1);
                    if (!blockedVertices.contains(right)) {
                        graph.addUndirectedEdge(current, right, edgeWeight(current, right, slowVertices));
                    }
                }

                if (row + 1 < rows) {
                    int down = vertex(cols, row + 1, col);
                    if (!blockedVertices.contains(down)) {
                        graph.addUndirectedEdge(current, down, edgeWeight(current, down, slowVertices));
                    }
                }
            }
        }

        return new Scenario(
                name,
                description,
                graph,
                new RouteRequest(startVertex, targetVertex),
                new GridMetadata(rows, cols, blockedVertices, slowVertices)
        );
    }

    private static double edgeWeight(int from, int to, Set<Integer> slowVertices) {
        double weight = BASE_WEIGHT;
        if (slowVertices.contains(from) || slowVertices.contains(to)) {
            weight *= CONGESTION_MULTIPLIER;
        }
        return weight;
    }

    private static Set<Integer> rectangle(
            int rows,
            int cols,
            int rowStart,
            int rowEnd,
            int colStart,
            int colEnd
    ) {
        Set<Integer> vertices = new LinkedHashSet<>();
        for (int row = rowStart; row <= rowEnd; row++) {
            for (int col = colStart; col <= colEnd; col++) {
                if (row >= 0 && row < rows && col >= 0 && col < cols) {
                    vertices.add(vertex(cols, row, col));
                }
            }
        }
        return vertices;
    }

    private static int vertex(int cols, int row, int col) {
        return row * cols + col;
    }
}
