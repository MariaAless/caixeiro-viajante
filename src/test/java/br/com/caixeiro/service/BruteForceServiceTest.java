package br.com.caixeiro.service;

import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.model.TspResult;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BruteForceServiceTest {

    private final BruteForceService service = new BruteForceService();

    @Test
    void shouldFindValidTour() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        assertTrue(result.hasTour());
        assertEquals(6, result.getPath().size());
    }

    @Test
    void shouldVisitEveryCityOnlyOnce() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        Set<Node> visited = new HashSet<>(
                result.getPath().subList(0, result.getPath().size() - 1)
        );

        assertEquals(graph.getNodes().size(), visited.size());
    }

    @Test
    void shouldReturnToStartingCity() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        Node first = result.getPath().get(0);
        Node last = result.getPath().get(result.getPath().size() - 1);

        assertSame(first, last);
    }

    @Test
    void shouldFindShortestPossibleTour() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        assertEquals(15.0, result.getDistance());
    }

    @Test
    void shouldReturnDistanceEqualToSumOfPathEdges() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        double sum = 0;

        for (int i = 0; i < result.getPath().size() - 1; i++) {
            Node from = result.getPath().get(i);
            Node to = result.getPath().get(i + 1);

            double weight = graph.getEdges().stream()
                    .filter(edge ->
                            (edge.getSource().equals(from)
                                    && edge.getDestination().equals(to))
                                    || (edge.getSource().equals(to)
                                    && edge.getDestination().equals(from)))
                    .mapToDouble(edge -> edge.getWeight())
                    .min()
                    .orElseThrow();

            sum += weight;
        }

        assertEquals(sum, result.getDistance());
    }

    @Test
    void shouldTestEveryPermutationOfFiveCityGraph() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        TspResult result = service.findShortestTour(graph, start);

        // 4 cidades permutadas = 4! = 24 permutações
        assertEquals(24, result.getEvaluatedPermutations());
        assertEquals(8, result.getValidTours());
    }

    @Test
    void shouldMatchSlideExampleWithFourCities() {

        // Exemplo do slide: 6 circuitos, o melhor custa 11
        Graph graph = new Graph();

        Node v1 = new Node("1", "v1");
        Node v2 = new Node("2", "v2");
        Node v3 = new Node("3", "v3");
        Node v4 = new Node("4", "v4");

        graph.addNode(v1);
        graph.addNode(v2);
        graph.addNode(v3);
        graph.addNode(v4);

        graph.addEdge(v1, v2, 1);
        graph.addEdge(v1, v3, 4);
        graph.addEdge(v1, v4, 6);
        graph.addEdge(v2, v3, 2);
        graph.addEdge(v2, v4, 3);
        graph.addEdge(v3, v4, 3);

        TspResult result = service.findShortestTour(graph, v1);

        assertEquals(11.0, result.getDistance());
        assertEquals(6, result.getEvaluatedPermutations());
        assertEquals(6, result.getValidTours());
    }

    @Test
    void shouldReturnNoTourWhenGraphHasNoHamiltonianCycle() {
        Graph graph = new Graph();

        Node first = new Node("1", "Cidade 1");
        Node second = new Node("2", "Cidade 2");
        Node third = new Node("3", "Cidade 3");

        graph.addNode(first);
        graph.addNode(second);
        graph.addNode(third);

        graph.addEdge(first, second, 5);
        graph.addEdge(second, third, 7);

        TspResult result = service.findShortestTour(graph, first);

        assertFalse(result.hasTour());
        assertTrue(Double.isInfinite(result.getDistance()));
    }

    @Test
    void shouldRejectStartingNodeOutsideGraph() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node outsideNode = new Node("99", "Cidade inexistente");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findShortestTour(graph, outsideNode)
        );
    }

    @Test
    void shouldRejectNullArguments() {
        Graph graph = GraphFactory.createFiveNodeGraph();
        Node start = graph.getNodes().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findShortestTour(null, start)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findShortestTour(graph, null)
        );
    }

    @Test
    void shouldRejectGraphLargerThanPermutationLimit() {
        Graph graph = GraphFactory.createEighteenNodeGraph();
        Node start = graph.getNodes().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.findShortestTour(graph, start)
        );
    }
}