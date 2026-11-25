package br.com.caixeiro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Graph {

    private final List<Node> nodes;
    private final List<Edge> edges;

    public Graph() {
        this.nodes = new ArrayList<>();
        this.edges = new ArrayList<>();
    }

    public void addNode(Node node) {
        boolean alreadyExists = nodes.stream()
                .anyMatch(existing -> existing.getId().equals(node.getId()));

        if (alreadyExists) {
            throw new IllegalArgumentException("Node already exists: " + node.getId());
        }

        nodes.add(node);
    }

    public void addEdge(Node source, Node destination, double weight) {

        if (!nodes.contains(source) || !nodes.contains(destination)) {
            throw new IllegalArgumentException("Both nodes must belong to the graph.");
        }

        if (weight < 0) {
            throw new IllegalArgumentException("Edge weight cannot be negative.");
        }

        Edge edge = new Edge(source, destination, weight);
        edges.add(edge);
    }

    public List<Node> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    public List<Edge> getEdges() {
        return Collections.unmodifiableList(edges);
    }
}
