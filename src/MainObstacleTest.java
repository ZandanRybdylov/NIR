import main.java.algorithms.*;
import main.java.graph.Graph;
import main.java.utils.ObstacleGraphFactory;
import main.java.utils.CountingPathFinder;

public class MainObstacleTest {
    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("A* vs ДЕЙКСТРА НА ГРАФЕ С ПРЕПЯТСТВИЕМ");
        System.out.println("=".repeat(70));

        System.out.println("\nСоздание сложного лабиринта 15x15...");
        Graph graph = createComplexMaze(15, 15);

        int start = 0;
        int end = 15*15 - 1;

        System.out.println("\nМаршрут: из (0,0) в (14,14) через сложный лабиринт");
        System.out.println("Прямой путь заблокирован, нужен длинный обход\n");

        testAlgorithm("Дейкстры", new DijkstraFinder(), graph, start, end);
        testAlgorithm("A* (Евклидова)", new AStarFinder(new AStarFinder.EuclideanHeuristic()), graph, start, end);
        testAlgorithm("A* (Манхэттен)", new AStarFinder(new AStarFinder.ManhattanHeuristic()), graph, start, end);

//        System.out.println("\n" + "=".repeat(70));
//        System.out.println("ВИЗУАЛИЗАЦИЯ ПУТИ:");
//        System.out.println("=".repeat(70));
//        visualizePath(graph, start, end);
    }

    private static Graph createComplexMaze(int rows, int cols) {
        Graph graph = ObstacleGraphFactory.createMazeGraph(rows, cols);
        return graph;
    }

    private static void testAlgorithm(String name, PathFinder finder, Graph graph, int start, int end) {
        System.out.println("\n--- " + name + " ---");

        long totalTime = 0;
        PathFinder.PathResult bestResult = null;

        for (int i = 0; i < 3; i++) {
            long startTime = System.nanoTime();
            PathFinder.PathResult result = finder.findPath(graph, start, end);
            long endTime = System.nanoTime();
            totalTime += (endTime - startTime);

            if (bestResult == null || result.path().size() < bestResult.path().size()) {
                bestResult = result;
            }

            try { Thread.sleep(10); } catch (InterruptedException e) {}
        }

        double avgTime = totalTime / (3.0 * 1_000_000);

        if (bestResult != null && !bestResult.path().isEmpty()) {
            System.out.printf("  Время: %.3f мс\n", avgTime);
            System.out.printf("  Длина пути: %.1f\n", bestResult.distance());
            System.out.printf("  Вершин в пути: %d\n", bestResult.path().size());

            if (bestResult.path().size() > 10) {
                System.out.printf("  Ключевые точки: [%d -> ... -> %d]\n",
                        bestResult.path().get(0), bestResult.path().get(bestResult.path().size()-1));
            }
        } else {
            System.out.println("  Путь не найден!");
        }
    }

    private static void visualizePath(Graph graph, int start, int end) {
        AStarFinder aStar = new AStarFinder(new AStarFinder.ManhattanHeuristic());
        PathFinder.PathResult result = aStar.findPath(graph, start, end);

        if (result.path().isEmpty()) {
            System.out.println("Путь не найден!");
            return;
        }

        int rows = 15;
        int cols = 15;
        char[][] grid = new char[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = '·';
            }
        }

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int v = i * cols + j;
                if (graph.getEdges(v).size() < 2) {
                    grid[i][j] = '█';
                }
            }
        }

        for (int vertex : result.path()) {
            int i = vertex / cols;
            int j = vertex % cols;
            if (grid[i][j] != '█') {
                grid[i][j] = '○';
            }
        }

        int startRow = start / cols;
        int startCol = start % cols;
        int endRow = end / cols;
        int endCol = end % cols;
        grid[startRow][startCol] = 'S';
        grid[endRow][endCol] = 'E';

        System.out.println("\nКарта лабиринта:");
        System.out.println("  S - старт, E - финиш, ○ - путь, █ - стена, · - свободно");
        System.out.println();

        for (int i = 0; i < rows; i++) {
            System.out.print("  ");
            for (int j = 0; j < cols; j++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }

        System.out.println("\nДлина найденного пути: " + result.path().size() + " шагов");
    }
}