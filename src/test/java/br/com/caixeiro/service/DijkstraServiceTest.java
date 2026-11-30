
package br.com.caixeiro.service;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraServiceTest {

    private final DijkstraService dijkstraService =
            new DijkstraService();

    @Test
    void shouldFindShortestPathBetweenTwoCities() {

        // Arrange
        Graph graph = GraphFactory.createFiveNodeGraph();

        Node origin = findNode(graph, "1");
        Node destination = findNode(graph, "5");

        // Act
        DijkstraResult result =
                dijkstraService.findShortestPath(
                        graph, origin, destination
                );

        // Assert
        assertEquals(6.0, result.getDistance());

        assertTrue(result.hasPath());

        assertEquals("1", result.getPath().get(0).getId());

        assertEquals(
                "5",
                result.getPath()
                        .get(result.getPath().size() - 1)
                        .getId()
        );
    }

    @Test
    void shouldReturnZeroWhenOriginEqualsDestination() {

        Graph graph = GraphFactory.createFiveNodeGraph();

        Node origin = findNode(graph, "1");

        DijkstraResult result =
                dijkstraService.findShortestPath(
                        graph, origin, origin
                );

        assertEquals(0.0, result.getDistance());
        assertEquals(1, result.getPath().size());
    }
    @Test
    void shouldFindShortestPathInSlideExample() {

        // Exemplo do slide: 0->1 (1), 0->2 (5), 1->3 (15), 2->3 (4)
        Graph graph = new Graph();

        Node n0 = new Node("0", "Cidade 0");
        Node n1 = new Node("1", "Cidade 1");
        Node n2 = new Node("2", "Cidade 2");
        Node n3 = new Node("3", "Cidade 3");

        graph.addNode(n0);
        graph.addNode(n1);
        graph.addNode(n2);
        graph.addNode(n3);

        graph.addEdge(n0, n1, 1);
        graph.addEdge(n0, n2, 5);
        graph.addEdge(n1, n3, 15);
        graph.addEdge(n2, n3, 4);

        DijkstraResult result =
                dijkstraService.findShortestPath(graph, n0, n3);

        assertEquals(9.0, result.getDistance());

        assertEquals(
                java.util.List.of("0", "2", "3"),
                result.getPath().stream().map(Node::getId).toList()
        );
    }

    @Test
    void shouldReturnNoPathWhenDestinationIsUnreachable() {

        Graph graph = new Graph();

        Node first = new Node("1", "Cidade 1");
        Node second = new Node("2", "Cidade 2");

        graph.addNode(first);
        graph.addNode(second);

        DijkstraResult result =
                dijkstraService.findShortestPath(graph, first, second);

        assertFalse(result.hasPath());
        assertTrue(Double.isInfinite(result.getDistance()));
    }

    @Test
    void shouldFindShortestPathsInEighteenCityGraph() {

        Graph graph = GraphFactory.createEighteenNodeGraph();

        Node origin = findNode(graph, "1");

        DijkstraResult toEighteen = dijkstraService.findShortestPath(
                graph, origin, findNode(graph, "18")
        );

        assertEquals(93.0, toEighteen.getDistance());

        assertEquals(
                java.util.List.of("1", "13", "14", "17", "18"),
                toEighteen.getPath().stream().map(Node::getId).toList()
        );

        DijkstraResult toSeven = dijkstraService.findShortestPath(
                graph, origin, findNode(graph, "7")
        );

        assertEquals(112.0, toSeven.getDistance());

        DijkstraResult toEleven = dijkstraService.findShortestPath(
                graph, origin, findNode(graph, "11")
        );

        assertEquals(107.0, toEleven.getDistance());
    }

    @Test
    void shouldNotBeFooledByDistanceUpdatesWhileNodesAreQueued() {

        // Teste de regressão da fila de prioridade.
        // Com a versão antiga (chave mutável), o resultado era 4.0.
        Graph graph = new Graph();

        Node n1 = new Node("1", "Cidade 1");
        Node n2 = new Node("2", "Cidade 2");
        Node n3 = new Node("3", "Cidade 3");
        Node n4 = new Node("4", "Cidade 4");

        graph.addNode(n1);
        graph.addNode(n2);
        graph.addNode(n3);
        graph.addNode(n4);

        graph.addEdge(n1, n2, 5);
        graph.addEdge(n1, n3, 7);
        graph.addEdge(n1, n4, 1);
        graph.addEdge(n2, n3, 1);
        graph.addEdge(n2, n4, 3);
        graph.addEdge(n3, n4, 1);

        DijkstraResult result =
                dijkstraService.findShortestPath(graph, n1, n2);

        // 1 -> 4 -> 3 -> 2 = 1 + 1 + 1
        assertEquals(3.0, result.getDistance());
    }

    @Test
    void shouldRejectOriginOutsideGraph() {

        Graph graph = GraphFactory.createFiveNodeGraph();

        Node outside = new Node("99", "Cidade inexistente");
        Node destination = findNode(graph, "1");

        assertThrows(
                IllegalArgumentException.class,
                () -> dijkstraService.findShortestPath(
                        graph, outside, destination
                )
        );
    }

    private Node findNode(Graph graph, String id) {

        return graph.getNodes().stream()
                .filter(node -> node.getId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}
