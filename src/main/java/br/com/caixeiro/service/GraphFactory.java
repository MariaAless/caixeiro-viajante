package br.com.caixeiro.service;

import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;

public class GraphFactory {
    private GraphFactory() {
    }

    public static Graph createFiveNodeGraph() {
        Graph graph = new Graph();

        Node[] nodes = new Node[6];

        for (int i = 1; i <= 5; i++) {
            nodes[i] = new Node(
                    String.valueOf(i),
                    "Cidade " + i
            );

            graph.addNode(nodes[i]);
        }

        graph.addEdge(nodes[1], nodes[2], 2);
        graph.addEdge(nodes[1], nodes[4], 3);
        graph.addEdge(nodes[1], nodes[5], 6);
        graph.addEdge(nodes[2], nodes[3], 4);
        graph.addEdge(nodes[2], nodes[4], 3);
        graph.addEdge(nodes[3], nodes[4], 7);
        graph.addEdge(nodes[3], nodes[5], 3);
        graph.addEdge(nodes[4], nodes[5], 3);

        return graph;
    }

    public static Graph createEighteenNodeGraph() {
        Graph graph = new Graph();

        Node[] nodes = new Node[19];

        for (int i = 1; i <= 18; i++) {
            nodes[i] = new Node(
                    String.valueOf(i),
                    "Cidade " + i
            );

            graph.addNode(nodes[i]);
        }

        // Connections starting from node 1
        graph.addEdge(nodes[1], nodes[2], 20);
        graph.addEdge(nodes[1], nodes[8], 29);
        graph.addEdge(nodes[1], nodes[12], 29);
        graph.addEdge(nodes[1], nodes[13], 37);

        // Connections starting from node 2
        graph.addEdge(nodes[2], nodes[3], 25);
        graph.addEdge(nodes[2], nodes[8], 28);
        graph.addEdge(nodes[2], nodes[12], 39);

        // Connections starting from node 3
        graph.addEdge(nodes[3], nodes[4], 25);
        graph.addEdge(nodes[3], nodes[8], 30);
        graph.addEdge(nodes[3], nodes[13], 54);

        // Connections starting from node 4
        graph.addEdge(nodes[4], nodes[5], 39);
        graph.addEdge(nodes[4], nodes[6], 32);
        graph.addEdge(nodes[4], nodes[7], 42);
        graph.addEdge(nodes[4], nodes[9], 23);
        graph.addEdge(nodes[4], nodes[10], 33);
        graph.addEdge(nodes[4], nodes[14], 56);

        // Connections starting from node 5
        graph.addEdge(nodes[5], nodes[6], 12);
        graph.addEdge(nodes[5], nodes[7], 26);
        graph.addEdge(nodes[5], nodes[10], 19);

        // Connections starting from node 6
        graph.addEdge(nodes[6], nodes[7], 17);
        graph.addEdge(nodes[6], nodes[10], 35);
        graph.addEdge(nodes[6], nodes[11], 30);

        // Connections starting from node 7
        graph.addEdge(nodes[7], nodes[11], 38);

        // Connections starting from node 8
        graph.addEdge(nodes[8], nodes[12], 25);
        graph.addEdge(nodes[8], nodes[13], 22);

        // Connections starting from node 9
        graph.addEdge(nodes[9], nodes[10], 26);
        graph.addEdge(nodes[9], nodes[13], 34);
        graph.addEdge(nodes[9], nodes[16], 43);

        // Connections starting from node 10
        graph.addEdge(nodes[10], nodes[11], 24);
        graph.addEdge(nodes[10], nodes[14], 30);
        graph.addEdge(nodes[10], nodes[15], 19);

        // Connections starting from node 11
        graph.addEdge(nodes[11], nodes[15], 26);
        graph.addEdge(nodes[11], nodes[18], 36);

        // Connections starting from node 12
        graph.addEdge(nodes[12], nodes[13], 27);
        graph.addEdge(nodes[12], nodes[16], 43);

        // Connections starting from node 13
        graph.addEdge(nodes[13], nodes[14], 24);
        graph.addEdge(nodes[13], nodes[16], 19);

        // Connections starting from node 14
        graph.addEdge(nodes[14], nodes[15], 20);
        graph.addEdge(nodes[14], nodes[16], 19);
        graph.addEdge(nodes[14], nodes[17], 17);

        // Connections starting from node 15
        graph.addEdge(nodes[15], nodes[17], 18);
        graph.addEdge(nodes[15], nodes[18], 21);

        // Connections starting from node 16
        graph.addEdge(nodes[16], nodes[17], 26);

        // Connections starting from node 17
        graph.addEdge(nodes[17], nodes[18], 15);

        return graph;
    }
}
