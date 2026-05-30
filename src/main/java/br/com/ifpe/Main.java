package br.com.ifpe;

import java.util.Locale;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        MetroGraph graph = new MetroGraph();
        AStar aStar = new AStar(graph);

        if (args.length >= 2) {
            runSingle(graph, aStar, args[0], args[1]);
            return;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("--todas")) {
            runAllCombinations(graph, aStar);
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Metro de Paris - Busca A* ===");
        System.out.print("Estacao de origem (E1 a E14): ");
        String origin = scanner.nextLine().trim();
        System.out.print("Estacao de destino (E1 a E14): ");
        String destination = scanner.nextLine().trim();
        runSingle(graph, aStar, origin, destination);
    }

    private static void runSingle(MetroGraph graph, AStar aStar, String originName, String destinationName) {
        int origin = MetroGraph.indexOf(originName);
        int destination = MetroGraph.indexOf(destinationName);

        if (origin < 0 || destination < 0) {
            System.out.println("Estacao invalida. Use E1, E2, ..., E14.");
            return;
        }

        MetroGraph.PathResult result = aStar.findPath(origin, destination);
        printResult(graph, originName.toUpperCase(), destinationName.toUpperCase(), result);
    }

    private static void runAllCombinations(MetroGraph graph, AStar aStar) {
        System.out.println("=== Todas as combinacoes de estacoes ===\n");
        for (int origin = 0; origin < MetroGraph.STATIONS.length; origin++) {
            for (int destination = 0; destination < MetroGraph.STATIONS.length; destination++) {
                if (origin == destination) {
                    continue;
                }
                MetroGraph.PathResult result = aStar.findPath(origin, destination);
                printResult(graph, MetroGraph.STATIONS[origin], MetroGraph.STATIONS[destination], result);
                System.out.println();
            }
        }
    }

    private static void printResult(MetroGraph graph, String origin, String destination, MetroGraph.PathResult result) {
        System.out.printf(Locale.US, "Origem: %s | Destino: %s%n", origin, destination);

        if (result == null) {
            System.out.println("Caminho nao encontrado.");
            return;
        }

        StringBuilder path = new StringBuilder();
        for (int i = 0; i < result.stations.size(); i++) {
            if (i > 0) {
                path.append(" -> ");
            }
            path.append(MetroGraph.STATIONS[result.stations.get(i)]);
        }

        System.out.println("Caminho: " + path);
        System.out.printf(Locale.US, "Tempo total: %.1f minutos%n", result.totalMinutes);
        System.out.println("Mudancas de linha: " + result.lineChanges);

        if (!result.lines.isEmpty()) {
            System.out.print("Linhas utilizadas: ");
            for (int i = 0; i < result.lines.size(); i++) {
                if (i > 0) {
                    System.out.print(" -> ");
                }
                System.out.print(MetroGraph.LINE_NAMES[result.lines.get(i)]);
            }
            System.out.println();
        }
    }
}
