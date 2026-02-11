import main.java.algorithms.*;
import main.java.graph.Graph;
import main.java.utils.GraphFactory;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТИРОВАНИЕ АЛГОРИТМОВ МАРШРУТИЗАЦИИ ===\n");

        testOnSize(5, 5);   // 25 вершин
        testOnSize(10, 10); // 100 вершин
        testOnSize(20, 20); // 400 вершин
        testOnSize(50, 50); // 2500 вершин
    }

    private static void testOnSize(int rows, int cols) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ТЕСТ НА ГРАФЕ " + rows + "x" + cols + " (" + (rows*cols) + " вершин)");
        System.out.println("=".repeat(60));

        try {
            Graph graph = GraphFactory.createGridGraph(rows, cols);
            int totalVertices = rows * cols;

            int start = 0;
            int middle = totalVertices / 2; // середина графа
            int end = totalVertices - 1;    // последняя вершина

            System.out.println("\nПараметры теста:");
            System.out.println("  Старт: вершина " + start + " (левый верхний угол)");
            System.out.println("  Середина: вершина " + middle);
            System.out.println("  Конец: вершина " + end + " (правый нижний угол)");

            System.out.println("\n--- АЛГОРИТМ ДЕЙКСТРЫ ---");
            testAlgorithm(new DijkstraFinder(), graph, start, middle, "Старт -> Середина");
            testAlgorithm(new DijkstraFinder(), graph, start, end, "Старт -> Конец");

            System.out.println("\n--- АЛГОРИТМ A* (ВСЕ ЭВРИСТИКИ) ---");

            AStarFinder.Heuristic[] heuristics = {
                    new AStarFinder.EuclideanHeuristic(),
                    new AStarFinder.ManhattanHeuristic(),
                    new AStarFinder.DiagonalHeuristic(),
                    new AStarFinder.ZeroHeuristic()
            };

            String[] heuristicNames = {"Евклидова", "Манхэттенская", "Диагональная", "Нулевая"};

            //до середины
            System.out.println("\nСТАРТ -> СЕРЕДИНА:");
            for (int i = 0; i < heuristics.length; i++) {
                testAlgorithmWithHeuristic(
                        new AStarFinder(heuristics[i]),
                        graph, start, middle,
                        heuristicNames[i]
                );
            }

            // до конца
            System.out.println("\nСТАРТ -> КОНЕЦ:");
            for (int i = 0; i < heuristics.length; i++) {
                testAlgorithmWithHeuristic(
                        new AStarFinder(heuristics[i]),
                        graph, start, end,
                        heuristicNames[i]
                );
            }

            if (totalVertices <= 400) {
                System.out.println("\n--- АЛГОРИТМ БЕЛЛМАНА-ФОРДА ---");
                testAlgorithm(new BellmanFordFinder(), graph, start, middle, "Старт -> Середина");
                testAlgorithm(new BellmanFordFinder(), graph, start, end, "Старт -> Конец");
            } else {
                System.out.println("\n--- АЛГОРИТМ БЕЛЛМАНА-ФОРДА ---");
                System.out.println("Пропущен: слишком большой граф для данного алгоритма");
            }

            // Сравнительный тест производительности всех алгоритмов
            System.out.println("\n--- СРАВНИТЕЛЬНЫЙ ТЕСТ ПРОИЗВОДИТЕЛЬНОСТИ ---");
            compareAllAlgorithms(graph, start, end, 5);

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testAlgorithm(PathFinder finder, Graph graph,
                                      int start, int end, String description) {
        try {
            System.out.println("\n" + description + ":");
            long startTime = System.nanoTime();
            PathFinder.PathResult result = finder.findPath(graph, start, end);
            long endTime = System.nanoTime();

            printResult(result, endTime - startTime);

        } catch (Exception e) {
            System.out.println("   Ошибка: " + e.getMessage());
        }
    }

    private static void testAlgorithmWithHeuristic(PathFinder finder, Graph graph,
                                                   int start, int end, String heuristicName) {
        try {
            System.out.print("  " + heuristicName + ": ");
            long startTime = System.nanoTime();
            PathFinder.PathResult result = finder.findPath(graph, start, end);
            long endTime = System.nanoTime();

            double timeMs = (endTime - startTime) / 1_000_000.0;
            System.out.printf("%.4f мс, длина: %.2f, вершин: %d\n",
                    timeMs, result.distance(), result.path().size());

        } catch (Exception e) {
            System.out.println("   Ошибка: " + e.getMessage());
        }
    }

    private static void printResult(PathFinder.PathResult result, long timeNanos) {
        if (result == null) {
            System.out.println("   Результат: null");
            return;
        }

        List<Integer> path = result.path();
        if (path == null || path.isEmpty()) {
            System.out.println("   Путь не найден");
        } else {
            System.out.println("   Длина пути: " + String.format("%.2f", result.distance()));
            System.out.println("   Количество вершин: " + path.size());
            System.out.println("   Время: " + String.format("%.4f", timeNanos / 1_000_000.0) + " мс");

            // Для коротких путей показываем полностью
            if (path.size() <= 15) {
                System.out.println("   Путь: " + path);
            } else {
                System.out.println("   Путь: [" + path.get(0) + ", " + path.get(1) + ", ..., "
                        + path.get(path.size()-2) + ", " + path.get(path.size()-1)
                        + "] (" + path.size() + " вершин)");
            }
        }
    }

    private static void comparePerformance(Graph graph, int start, int end, int iterations) {
        PathFinder[] algorithms = {
                new DijkstraFinder(),
                new AStarFinder(new AStarFinder.EuclideanHeuristic())
        };

        String[] names = {"Дейкстры", "A* (Евклид)"};

        System.out.println("Среднее время за " + iterations + " запусков:");

        for (int i = 0; i < algorithms.length; i++) {
            long totalTime = 0;
            boolean success = true;

            for (int j = 0; j < iterations; j++) {
                try {
                    long startTime = System.nanoTime();
                    algorithms[i].findPath(graph, start, end);
                    long endTime = System.nanoTime();
                    totalTime += (endTime - startTime);

                    // Даем JVM "отдохнуть" между запусками
                    if (j < iterations - 1) {
                        Thread.sleep(10);
                    }

                } catch (Exception e) {
                    success = false;
                    break;
                }
            }

            if (success) {
                double avgTime = totalTime / (iterations * 1_000_000.0);
                System.out.printf("  %-15s: %.4f мс\n", names[i], avgTime);
            } else {
                System.out.println("  " + names[i] + ": ошибка");
            }
        }
    }

    private static void compareAllAlgorithms(Graph graph, int start, int end, int iterations) {
        PathFinder[] algorithms = {
                new DijkstraFinder(),
                new AStarFinder(new AStarFinder.EuclideanHeuristic()),
                new AStarFinder(new AStarFinder.ManhattanHeuristic()),
                new AStarFinder(new AStarFinder.DiagonalHeuristic()),
                new AStarFinder(new AStarFinder.ZeroHeuristic())
        };

        String[] names = {
                "Дейкстры",
                "A* (Евклид)",
                "A* (Манхэттен)",
                "A* (Диагональ)",
                "A* (Нулевая)"
        };

        System.out.println("Среднее время за " + iterations + " запусков (от лучшего к худшему):");
        System.out.println("Алгоритм            | Время (мс) | Отн. скорость");
        System.out.println("--------------------|------------|---------------");

        double[] avgTimes = new double[algorithms.length];

        for (int i = 0; i < algorithms.length; i++) {
            long totalTime = 0;
            boolean success = true;

            for (int j = 0; j < iterations; j++) {
                try {
                    long startTime = System.nanoTime();
                    algorithms[i].findPath(graph, start, end);
                    long endTime = System.nanoTime();
                    totalTime += (endTime - startTime);

                    if (j < iterations - 1) {
                        Thread.sleep(5);
                    }

                } catch (Exception e) {
                    success = false;
                    break;
                }
            }

            if (success) {
                avgTimes[i] = totalTime / (iterations * 1_000_000.0);
            } else {
                avgTimes[i] = Double.MAX_VALUE;
            }
        }

        double minTime = Double.MAX_VALUE;
        for (double time : avgTimes) {
            if (time < minTime) minTime = time;
        }

        for (int i = 0; i < algorithms.length; i++) {
            if (avgTimes[i] < Double.MAX_VALUE) {
                double relativeSpeed = avgTimes[i] / minTime;
                System.out.printf("%-19s | %-10.4f | %.2f×\n",
                        names[i], avgTimes[i], relativeSpeed);
            }
        }

        System.out.println("\n★ ЛУЧШИЙ АЛГОРИТМ ДЛЯ СЕТКИ: " +
                (minTime == avgTimes[0] ? "Дейкстры" :
                        minTime == avgTimes[1] ? "A* (Евклид)" :
                                minTime == avgTimes[2] ? "A* (Манхэттен)" :
                                        minTime == avgTimes[3] ? "A* (Диагональ)" : "A* (Нулевая)"));
    }
}
