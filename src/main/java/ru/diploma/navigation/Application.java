package ru.diploma.navigation;

import ru.diploma.navigation.algorithm.AStarAlgorithm;
import ru.diploma.navigation.algorithm.BellmanFordAlgorithm;
import ru.diploma.navigation.algorithm.DijkstraAlgorithm;
import ru.diploma.navigation.algorithm.FloydWarshallAlgorithm;
import ru.diploma.navigation.algorithm.Heuristic;
import ru.diploma.navigation.model.Route;
import ru.diploma.navigation.model.RoutingResult;
import ru.diploma.navigation.model.Scenario;
import ru.diploma.navigation.model.ScenarioReport;
import ru.diploma.navigation.scenario.ScenarioFactory;
import ru.diploma.navigation.service.AlgorithmFactory;
import ru.diploma.navigation.service.BenchmarkMode;
import ru.diploma.navigation.service.NavigationSystem;
import ru.diploma.navigation.service.RouteComparisonService;
import ru.diploma.navigation.ui.ConsoleReportPrinter;
import ru.diploma.navigation.ui.GridScenarioRenderer;

import java.util.List;

public final class Application {
    private Application() {
    }

    public static void main(String[] args) {
        List<AlgorithmFactory> algorithms = List.of(
                new AlgorithmFactory("Дейкстра", DijkstraAlgorithm::new),
                new AlgorithmFactory("A* (Манхэттенская)", () -> new AStarAlgorithm(Heuristic.MANHATTAN)),
                new AlgorithmFactory("A* (Евклидова)", () -> new AStarAlgorithm(Heuristic.EUCLIDEAN)),
                new AlgorithmFactory("A* (Нулевая эвристика)", () -> new AStarAlgorithm(Heuristic.ZERO)),
                new AlgorithmFactory("Беллман-Форд", BellmanFordAlgorithm::new),
                new AlgorithmFactory("Флойд-Уоршелл", FloydWarshallAlgorithm::new)
        );

        List<Scenario> scenarios = ScenarioFactory.createDefaultScenarios();
        RouteComparisonService comparisonService = new RouteComparisonService();
        GridScenarioRenderer renderer = new GridScenarioRenderer();

        ConsoleReportPrinter.printHeader();

        for (Scenario scenario : scenarios) {
            NavigationSystem navigationSystem = new NavigationSystem(scenario.graph());
            for (AlgorithmFactory algorithm : algorithms) {
                navigationSystem.registerAlgorithm(algorithm);
            }

            RoutingResult previewResult = navigationSystem.buildRoute(
                    "A* (Манхэттенская)",
                    scenario.request()
            );
            Route previewRoute = previewResult.route();

            ScenarioReport coldStartReport = comparisonService.compare(
                    scenario,
                    algorithms,
                    BenchmarkMode.COLD_START,
                    1,
                    7
            );

            ScenarioReport reusedInstanceReport = comparisonService.compare(
                    scenario,
                    algorithms,
                    BenchmarkMode.REUSED_INSTANCE,
                    1,
                    7
            );

            ConsoleReportPrinter.printScenarioOverview(
                    scenario,
                    previewResult,
                    renderer.render(scenario, previewRoute)
            );
            ConsoleReportPrinter.printScenarioReport(coldStartReport);
            ConsoleReportPrinter.printScenarioReport(reusedInstanceReport);
        }
    }
}
