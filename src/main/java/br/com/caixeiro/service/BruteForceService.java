package br.com.caixeiro.service;

import br.com.caixeiro.model.Edge;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.model.TspResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Caixeiro-Viajante por força bruta: gera todas as permutações das
 * cidades (com a origem fixa), calcula o custo de cada circuito e
 * guarda o menor. Complexidade O(n!), por isso há um limite de cidades.
 */
public class BruteForceService {

    // 10! = 3,6 milhões de permutações (menos de 1 segundo).
    // Acima disso o tempo cresce de forma fatorial e se torna inviável.
    public static final int PERMUTATION_LIMIT = 11;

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

        if (graph.getNodes().size() > PERMUTATION_LIMIT) {
            throw new IllegalArgumentException(
                    "Too many cities for brute force. Limit: "
                            + PERMUTATION_LIMIT
            );
        }

        Map<Node, Map<Node, Double>> adjacency = buildAdjacency(graph);

        // A origem fica fixa; só as demais cidades são permutadas
        List<Node> others = new ArrayList<>(graph.getNodes());
        others.remove(start);

        Search search = new Search();

        permute(others.toArray(new Node[0]), 0, start, adjacency, search);

        if (search.bestOrder == null) {
            return new TspResult(
                    List.of(),
                    Double.POSITIVE_INFINITY,
                    search.evaluated,
                    search.valid
            );
        }

        List<Node> path = new ArrayList<>();
        path.add(start);
        path.addAll(Arrays.asList(search.bestOrder));
        path.add(start);

        return new TspResult(
                path,
                search.bestDistance,
                search.evaluated,
                search.valid
        );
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
            adjacency.get(source).merge(destination, weight, Math::min);
            adjacency.get(destination).merge(source, weight, Math::min);
        }

        return adjacency;
    }

    private void permute(
            Node[] cities,
            int index,
            Node start,
            Map<Node, Map<Node, Double>> adjacency,
            Search search
    ) {

        // Permutação completa: calcula o custo do circuito
        if (index == cities.length) {

            search.evaluated++;

            double total = 0;
            Node previous = start;

            for (Node city : cities) {

                Double weight = adjacency.get(previous).get(city);

                // Aresta inexistente: permutação inválida
                if (weight == null) {
                    return;
                }

                total += weight;
                previous = city;
            }

            Double returnWeight = adjacency.get(previous).get(start);

            if (returnWeight == null) {
                return;
            }

            total += returnWeight;
            search.valid++;

            if (total < search.bestDistance) {
                search.bestDistance = total;
                search.bestOrder = cities.clone();
            }

            return;
        }

        // Troca cada cidade para a posição atual e permuta o restante
        for (int i = index; i < cities.length; i++) {

            swap(cities, index, i);
            permute(cities, index + 1, start, adjacency, search);
            swap(cities, index, i);
        }
    }

    private void swap(Node[] cities, int first, int second) {
        Node temp = cities[first];
        cities[first] = cities[second];
        cities[second] = temp;
    }

    private static class Search {
        Node[] bestOrder;
        double bestDistance = Double.POSITIVE_INFINITY;
        long evaluated;
        long valid;
    }
}