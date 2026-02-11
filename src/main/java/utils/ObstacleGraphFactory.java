package main.java.utils;

import main.java.graph.AdjacencyListGraph;
import main.java.graph.Graph;
import java.util.Random;

public class ObstacleGraphFactory {
    private static final Random RANDOM = new Random(42);

    /**
     * Создает граф сетки с вертикальным препятствием посередине
     */
    public static Graph createGridWithVerticalWall(int rows, int cols) {
        System.out.println("Создание графа " + rows + "x" + cols + " с ВЕРТИКАЛЬНОЙ СТЕНОЙ...");

        int vertexCount = rows * cols;
        AdjacencyListGraph graph = new AdjacencyListGraph(vertexCount);

        // 1. Установка координат вершин
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int vertexId = i * cols + j;
                graph.setVertexPosition(vertexId, j * 100.0, i * 100.0);
            }
        }

        int wallCol = cols / 2;
        int wallStartRow = rows / 4;
        int wallEndRow = 3 * rows / 4;

        int edgeCount = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int current = i * cols + j;
                boolean isWall = (j == wallCol && i >= wallStartRow && i <= wallEndRow);

                if (j < cols - 1) {
                    int right = current + 1;
                    boolean rightIsWall = (j+1 == wallCol && i >= wallStartRow && i <= wallEndRow);

                    if (!(isWall && rightIsWall)) {
                        double weight = 100 + RANDOM.nextDouble() * 50;
                        graph.addEdge(current, right, weight, true);
                        edgeCount += 2;
                    }
                }

                if (i < rows - 1) {
                    int down = current + cols;
                    boolean downIsWall = (j == wallCol && i+1 >= wallStartRow && i+1 <= wallEndRow);

                    if (!(isWall && downIsWall)) {
                        double weight = 100 + RANDOM.nextDouble() * 50;
                        graph.addEdge(current, down, weight, true);
                        edgeCount += 2;
                    }
                }
            }
        }

        System.out.println("Создано: " + vertexCount + " вершин, " + edgeCount + " ребер");
        System.out.println("СТЕНА: колонка " + wallCol + " от строки " + wallStartRow + " до " + wallEndRow);
        return graph;
    }

    /**
     * Создает граф с П-образным препятствием (лабиринт)
     */
    public static Graph createMazeGraph(int rows, int cols) {
        System.out.println("Создание графа-ЛАБИРИНТА " + rows + "x" + cols + "...");

        int vertexCount = rows * cols;
        AdjacencyListGraph graph = new AdjacencyListGraph(vertexCount);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int vertexId = i * cols + j;
                graph.setVertexPosition(vertexId, j * 100.0, i * 100.0);
            }
        }

        int edgeCount = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int current = i * cols + j;
                boolean isObstacle = isMazeObstacle(i, j, rows, cols);

                if (j < cols - 1) {
                    int right = current + 1;
                    boolean rightIsObstacle = isMazeObstacle(i, j+1, rows, cols);

                    if (!(isObstacle && rightIsObstacle)) {
                        double weight = 100 + RANDOM.nextDouble() * 50;
                        graph.addEdge(current, right, weight, true);
                        edgeCount += 2;
                    }
                }

                if (i < rows - 1) {
                    int down = current + cols;
                    boolean downIsObstacle = isMazeObstacle(i+1, j, rows, cols);

                    if (!(isObstacle && downIsObstacle)) {
                        double weight = 100 + RANDOM.nextDouble() * 50;
                        graph.addEdge(current, down, weight, true);
                        edgeCount += 2;
                    }
                }
            }
        }

        System.out.println("Создано: " + vertexCount + " вершин, " + edgeCount + " ребер");
        System.out.println("П-образное препятствие заставляет искать длинный обходной путь");
        return graph;
    }

    private static boolean isMazeObstacle(int row, int col, int rows, int cols) {
        int centerRow = rows / 2;
        int centerCol = cols / 2;

        if (col == centerCol && row >= centerRow - 2 && row <= centerRow + 2) {
            return true;
        }

        if (row == centerRow + 2 && col >= centerCol - 3 && col <= centerCol + 3) {
            return true;
        }

        if (row == centerRow - 2 && col >= centerCol - 3 && col <= centerCol) {
            return true;
        }

        return false;
    }

    /**
     * Создает граф с несколькими случайными препятствиями
     */
    public static Graph createGraphWithRandomObstacles(int rows, int cols, int numObstacles) {
        System.out.println("Создание графа " + rows + "x" + cols + " с " + numObstacles + " препятствиями...");

        int vertexCount = rows * cols;
        AdjacencyListGraph graph = new AdjacencyListGraph(vertexCount);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int vertexId = i * cols + j;
                graph.setVertexPosition(vertexId, j * 100.0, i * 100.0);
            }
        }

        boolean[][] isObstacle = new boolean[rows][cols];
        for (int obs = 0; obs < numObstacles; obs++) {
            int centerRow = RANDOM.nextInt(rows - 4) + 2;
            int centerCol = RANDOM.nextInt(cols - 4) + 2;
            int size = RANDOM.nextInt(3) + 2;

            for (int i = Math.max(0, centerRow - size); i <= Math.min(rows-1, centerRow + size); i++) {
                for (int j = Math.max(0, centerCol - size); j <= Math.min(cols-1, centerCol + size); j++) {
                    if (RANDOM.nextDouble() > 0.3) {
                        isObstacle[i][j] = true;
                    }
                }
            }
        }

        int edgeCount = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int current = i * cols + j;
                if (isObstacle[i][j]) continue;

                if (j < cols - 1 && !isObstacle[i][j+1]) {
                    double weight = 100 + RANDOM.nextDouble() * 50;
                    graph.addEdge(current, current + 1, weight, true);
                    edgeCount += 2;
                }

                if (i < rows - 1 && !isObstacle[i+1][j]) {
                    double weight = 100 + RANDOM.nextDouble() * 50;
                    graph.addEdge(current, current + cols, weight, true);
                    edgeCount += 2;
                }
            }
        }

        System.out.println("Создано: " + vertexCount + " вершин, " + edgeCount + " ребер");
        System.out.println("Случайные препятствия создают сложный лабиринт");
        return graph;
    }
}
