package br.com.ifpe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MetroGraph {

    public static final String[] STATIONS = {
            "E1", "E2", "E3", "E4", "E5", "E6", "E7",
            "E8", "E9", "E10", "E11", "E12", "E13", "E14"
    };

    public static final String[] LINE_NAMES = {"Azul", "Amarela", "Vermelha", "Verde"};

    private static final double SPEED_KMH = 30.0;
    private static final double LINE_CHANGE_MINUTES = 5.0;

    private final List<Edge> edges = new ArrayList<>();
    private final double[][] straightLine;

    public MetroGraph() {
        straightLine = buildStraightLineMatrix();
        buildEdges();
    }

    public static int indexOf(String station) {
        for (int i = 0; i < STATIONS.length; i++) {
            if (STATIONS[i].equalsIgnoreCase(station)) {
                return i;
            }
        }
        return -1;
    }

    public static double travelMinutes(double distanceKm) {
        return (distanceKm / SPEED_KMH) * 60.0;
    }

    public static double lineChangeMinutes() {
        return LINE_CHANGE_MINUTES;
    }

    public List<Edge> edgesFrom(int station) {
        List<Edge> result = new ArrayList<>();
        for (Edge edge : edges) {
            if (edge.from == station) {
                result.add(edge);
            }
        }
        return result;
    }

    public double heuristic(int from, int to) {
        return travelMinutes(straightLine[from][to]);
    }

    private void addEdge(int a, int b, double distanceKm, int... lines) {
        Set<Integer> lineSet = new HashSet<>();
        for (int line : lines) {
            lineSet.add(line);
        }
        edges.add(new Edge(a, b, distanceKm, lineSet));
        edges.add(new Edge(b, a, distanceKm, new HashSet<>(lineSet)));
    }

    private void buildEdges() {
        // Linha Azul: E1-E2-E3-E4-E5, E5-E6, E5-E7
        addEdge(0, 1, 11, 0);
        addEdge(1, 2, 9, 0);
        addEdge(2, 3, 7, 0);
        addEdge(3, 4, 14, 0);
        addEdge(4, 5, 3, 0);
        addEdge(4, 6, 2, 0);

        // Linha Amarela: E10-E2, E2-E9, E9-E8, E8-E4, E4-E5
        addEdge(9, 1, 4, 1);
        addEdge(1, 8, 11, 1);
        addEdge(8, 7, 10, 1);
        addEdge(7, 3, 16, 1);
        addEdge(3, 4, 14, 1);

        // Linha Vermelha: E11-E9, E9-E3, E3-E13
        addEdge(10, 8, 14, 2);
        addEdge(8, 2, 10, 2);
        addEdge(2, 12, 19, 2);

        // Linha Verde: E12-E8, E8-E4, E4-E13, E13-E14
        addEdge(11, 7, 7, 3);
        addEdge(7, 3, 16, 3);
        addEdge(3, 12, 12, 3);
        addEdge(12, 13, 5, 3);

        // Conexao adicional da tabela de distancias reais
        addEdge(4, 7, 33, 1);
    }

    private double[][] buildStraightLineMatrix() {
        double[][] matrix = new double[14][14];
        double[][] data = {
                {0, 11, 20, 27, 40, 43, 39, 28, 18, 10, 18, 30, 30, 32},
                {11, 0, 9, 16, 29, 32, 28, 19, 11, 4, 17, 23, 21, 24},
                {20, 9, 0, 7, 20, 22, 19, 15, 10, 11, 21, 21, 13, 18},
                {27, 16, 7, 0, 13, 16, 12, 13, 13, 18, 26, 21, 11, 17},
                {40, 29, 20, 13, 0, 3, 2, 21, 25, 31, 38, 27, 16, 20},
                {43, 32, 22, 16, 3, 0, 4, 23, 28, 33, 41, 30, 17, 20},
                {39, 28, 19, 12, 2, 4, 0, 22, 25, 29, 38, 28, 13, 17},
                {28, 19, 15, 13, 21, 23, 22, 0, 9, 22, 18, 7, 25, 30},
                {18, 11, 10, 13, 25, 28, 25, 9, 0, 13, 12, 12, 23, 28},
                {10, 4, 11, 18, 31, 33, 29, 22, 13, 0, 20, 27, 20, 23},
                {18, 17, 21, 26, 38, 41, 38, 18, 12, 20, 0, 15, 35, 39},
                {30, 23, 21, 21, 27, 30, 28, 7, 12, 27, 15, 0, 31, 37},
                {30, 21, 13, 11, 16, 17, 13, 25, 23, 20, 35, 31, 0, 5},
                {32, 24, 18, 17, 20, 20, 17, 30, 28, 23, 39, 37, 5, 0}
        };
        for (int i = 0; i < 14; i++) {
            matrix[i] = Arrays.copyOf(data[i], 14);
        }
        return matrix;
    }

    public static final class Edge {
        public final int from;
        public final int to;
        public final double distanceKm;
        public final Set<Integer> lines;

        public Edge(int from, int to, double distanceKm, Set<Integer> lines) {
            this.from = from;
            this.to = to;
            this.distanceKm = distanceKm;
            this.lines = lines;
        }
    }

    public static final class PathResult {
        public final List<Integer> stations;
        public final List<Integer> lines;
        public final double totalMinutes;
        public final int lineChanges;

        public PathResult(List<Integer> stations, List<Integer> lines, double totalMinutes, int lineChanges) {
            this.stations = stations;
            this.lines = lines;
            this.totalMinutes = totalMinutes;
            this.lineChanges = lineChanges;
        }
    }
}
