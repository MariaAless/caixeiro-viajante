
package br.com.caixeiro.service;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Edge;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;

import java.util.*;

public class DijkstraService {

    public DijkstraResult findShortestPath(
            Graph graph,
            Node origin,
            Node destination
    ) {

        // Verifica se a origem e o destino pertencem ao grafo
        if (!graph.getNodes().contains(origin)
                || !graph.getNodes().contains(destination)) {
            throw new IllegalArgumentException(
                    "Origin and destination must belong to the graph."
            );
        }

        // Guarda a menor distância conhecida de cada cidade
        Map<Node, Double> distances = new HashMap<>();

        // Guarda o predecessor de cada cidade
        Map<Node, Node> predecessors = new HashMap<>();

        // Guarda as cidades que já foram processadas
        Set<Node> visited = new HashSet<>();

        // Fila de prioridade: menor distância primeiro.
        // Cada entrada guarda a distância do momento da inserção.
        PriorityQueue<Map.Entry<Node, Double>> queue = new PriorityQueue<>(
                Map.Entry.comparingByValue()
        );

        // Inicializa todas as distâncias como infinito
        for (Node node : graph.getNodes()) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }

        // A distância da origem até ela mesma é zero
        distances.put(origin, 0.0);

        queue.add(Map.entry(origin, 0.0));

        // Executa o algoritmo
        while (!queue.isEmpty()) {

            Node current = queue.poll().getKey();

            // Ignora cidades já processadas
            if (!visited.add(current)) {
                continue;
            }

            // Se chegamos ao destino, podemos encerrar
            if (current.equals(destination)) {
                break;
            }

            // Analisa todas as arestas do grafo
            for (Edge edge : graph.getEdges()) {

                Node neighbor = null;

                // O grafo é não direcionado:
                // podemos percorrer a aresta nos dois sentidos
                if (edge.getSource().equals(current)) {
                    neighbor = edge.getDestination();

                } else if (edge.getDestination().equals(current)) {
                    neighbor = edge.getSource();
                }

                if (neighbor == null || visited.contains(neighbor)) {
                    continue;
                }

                // Calcula a nova distância
                double newDistance =
                        distances.get(current) + edge.getWeight();

                // Relaxamento da aresta
                if (newDistance < distances.get(neighbor)) {

                    distances.put(neighbor, newDistance);

                    // Registra de onde viemos
                    predecessors.put(neighbor, current);

                    // Insere novamente na fila com a nova distância
                    queue.add(Map.entry(neighbor, newDistance));
                }
            }
        }

        // Verifica se existe caminho até o destino
        if (distances.get(destination) == Double.POSITIVE_INFINITY) {
            return new DijkstraResult(
                    Collections.emptyList(),
                    Double.POSITIVE_INFINITY
            );
        }

        // Reconstrói o caminho encontrado
        List<Node> path = new ArrayList<>();

        Node current = destination;

        while (current != null) {
            path.add(current);
            current = predecessors.get(current);
        }

        // Inverte para apresentar da origem ao destino
        Collections.reverse(path);

        return new DijkstraResult(
                path,
                distances.get(destination)
        );
    }

}
