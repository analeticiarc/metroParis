package br.com.ifpe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class AStar {

    private final MetroGraph graph;

    public AStar(MetroGraph graph) {
        this.graph = graph;
    }

    public MetroGraph.PathResult findPath(int origin, int destination) {
        if (origin == destination) {
            return new MetroGraph.PathResult(
                    List.of(origin),
                    List.of(),
                    0,
                    0
            );
        }

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        Map<String, Double> bestCost = new HashMap<>();

        Node start = new Node(origin, -1, 0, graph.heuristic(origin, destination), null, null);
        open.add(start);
        bestCost.put(key(origin, -1), 0.0);

        while (!open.isEmpty()) {
            Node current = open.poll();
            String currentKey = key(current.station, current.line);
            if (current.g > bestCost.getOrDefault(currentKey, Double.MAX_VALUE)) {
                continue;
            }

            if (current.station == destination) {
                return buildResult(current);
            }

            for (MetroGraph.Edge edge : graph.edgesFrom(current.station)) {
                double travel = MetroGraph.travelMinutes(edge.distanceKm);

                for (int nextLine : edge.lines) {
                    double stepCost = travel;
                    if (current.line != -1 && current.line != nextLine) {
                        stepCost += MetroGraph.lineChangeMinutes();
                    }

                    double newG = current.g + stepCost;
                    String nextKey = key(edge.to, nextLine);

                    if (newG >= bestCost.getOrDefault(nextKey, Double.MAX_VALUE)) {
                        continue;
                    }

                    bestCost.put(nextKey, newG);
                    double h = graph.heuristic(edge.to, destination);
                    open.add(new Node(edge.to, nextLine, newG, newG + h, current, edge));
                }
            }
        }

        return null;
    }

    private MetroGraph.PathResult buildResult(Node node) {
        List<Integer> stations = new ArrayList<>();
        List<Integer> lines = new ArrayList<>();
        List<MetroGraph.Edge> traversed = new ArrayList<>();

        Node cursor = node;
        while (cursor.parent != null) {
            stations.add(cursor.station);
            lines.add(cursor.line);
            traversed.add(cursor.edgeUsed);
            cursor = cursor.parent;
        }
        stations.add(cursor.station);

        Collections.reverse(stations);
        Collections.reverse(lines);
        Collections.reverse(traversed);

        int changes = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (!lines.get(i).equals(lines.get(i - 1))) {
                changes++;
            }
        }

        return new MetroGraph.PathResult(stations, lines, node.g, changes);
    }

    private String key(int station, int line) {
        return station + ":" + line;
    }

    private static final class Node {
        final int station;
        final int line;
        final double g;
        final double f;
        final Node parent;
        final MetroGraph.Edge edgeUsed;

        Node(int station, int line, double g, double f, Node parent, MetroGraph.Edge edgeUsed) {
            this.station = station;
            this.line = line;
            this.g = g;
            this.f = f;
            this.parent = parent;
            this.edgeUsed = edgeUsed;
        }
    }
}
