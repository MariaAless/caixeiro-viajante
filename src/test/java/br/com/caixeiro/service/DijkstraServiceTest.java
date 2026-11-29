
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

    private Node findNode(Graph graph, String id) {

        return graph.getNodes().stream()
                .filter(node -> node.getId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}
