
package br.com.caixeiro.service;

import br.com.caixeiro.model.Edge;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.model.TspResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BruteForceService {

    public TspResult findShortestTour(Graph graph, Node start) {

        if (graph == null || start == null) {
            throw new IllegalArgumentException(
                    "Graph and starting node cannot be null."
            );
        }

        if (!graph.getNodes().contains(start)) {
            throw new IllegalArgumentException(
                    "Starting node must belong to the graph."
            );
        }

        Map<Node, Map<Node, Double>> adjacency = buildAdjacency(graph);

        List<Node> currentPath = new ArrayList<>();
        Set<Node> visited = new HashSet<>();

        List<Node> bestPath = new ArrayList<>();
        double[] bestDistance = {Double.POSITIVE_INFINITY};

        currentPath.add(start);
        visited.add(start);

        searchTours(
                start,
                start,
                graph.getNodes().size(),
                adjacency,
                currentPath,
                visited,
                bestPath,
                bestDistance,
                0
        );

        return new TspResult(bestPath, bestDistance[0]);
    }

    private Map<Node, Map<Node, Double>> buildAdjacency(Graph graph) {

        Map<Node, Map<Node, Double>> adjacency = new HashMap<>();

        for (Node node : graph.getNodes()) {
            adjacency.put(node, new HashMap<>());
        }

        for (Edge edge : graph.getEdges()) {

            Node source = edge.getSource();
            Node destination = edge.getDestination();
            double weight = edge.getWeight();

            // Grafo não direcionado: registra os dois sentidos
            adjacency.get(source).merge(
                    destination,
                    weight,
                    Math::min
            );

            adjacency.get(destination).merge(
                    source,
                    weight,
                    Math::min
            );
        }

        return adjacency;
    }

    private void searchTours(
            Node start,
            Node current,
            int totalNodes,
            Map<Node, Map<Node, Double>> adjacency,
            List<Node> currentPath,
            Set<Node> visited,
            List<Node> bestPath,
            double[] bestDistance,
            double currentDistance
    ) {

        // Todas as cidades foram visitadas
        if (visited.size() == totalNodes) {

            // Verifica se existe conexão de retorno à origem
            Double returnWeight = adjacency.get(current).get(start);

            if (returnWeight == null) {
                return;
            }

            double totalDistance = currentDistance + returnWeight;

            // Atualiza a melhor solução encontrada
            if (totalDistance < bestDistance[0]) {

                bestDistance[0] = totalDistance;

                bestPath.clear();
                bestPath.addAll(currentPath);
                bestPath.add(start);
            }

            return;
        }

        // Experimenta todas as cidades ainda não visitadas
        for (Node next : adjacency.get(current).keySet()) {

            if (visited.contains(next)) {
                continue;
            }

            double weight = adjacency.get(current).get(next);

            // Escolhe a próxima cidade
            visited.add(next);
            currentPath.add(next);

            // Continua procurando o circuito
            searchTours(
                    start,
                    next,
                    totalNodes,
                    adjacency,
                    currentPath,
                    visited,
                    bestPath,
                    bestDistance,
                    currentDistance + weight
            );

            // Backtracking: desfaz a escolha anterior
            currentPath.remove(currentPath.size() - 1);
            visited.remove(next);
        }
    }
}
