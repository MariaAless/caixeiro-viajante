
package br.com.caixeiro.view;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Edge;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class GraphView extends Pane {

    private static final double NODE_RADIUS = 18;
    private static final double PADDING = 35;

    private String originCity;
    private String destinationCity;

    private Graph graph;

    private List<Node> shortestPath = List.of();

    public GraphView(Graph graph) {
        this.graph = graph;

        setMinSize(300, 300);
        setPrefSize(600, 500);

        setStyle("-fx-background-color: #101A2B;");

        widthProperty().addListener(
                (observable, oldValue, newValue) -> render()
        );

        heightProperty().addListener(
                (observable, oldValue, newValue) -> render()
        );

        render();
    }

    public void updateGraph(Graph graph) {
        this.graph = graph;
        this.shortestPath = List.of();
        render();
    }

    public void updateSelectedCities(
            String originCity,
            String destinationCity
    ) {
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.shortestPath = List.of();
        render();
    }

    public void highlightShortestPath(DijkstraResult result) {
        if (result == null || !result.hasPath()) {
            shortestPath = List.of();
        } else {
            shortestPath = result.getPath();
        }

        render();
    }
    public void highlightTour(List<Node> tour) {

        if (tour == null || tour.isEmpty()) {
            shortestPath = List.of();
        } else {
            shortestPath = tour;
        }

        render();
    }

    private void render() {
        getChildren().clear();

        double width = getWidth();
        double height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        Map<Node, Point2D> positions =
                calculatePositions(width, height);

        Set<String> highlightedEdges = new HashSet<>();

        for (int i = 0; i < shortestPath.size() - 1; i++) {
            highlightedEdges.add(
                    getEdgeKey(
                            shortestPath.get(i),
                            shortestPath.get(i + 1)
                    )
            );
        }

        // Draw edges before nodes
        for (Edge edge : graph.getEdges()) {

            Point2D source = positions.get(edge.getSource());
            Point2D destination = positions.get(edge.getDestination());

            if (source == null || destination == null) {
                continue;
            }

            boolean isHighlighted = highlightedEdges.contains(
                    getEdgeKey(edge.getSource(), edge.getDestination())
            );

            Line line = new Line(
                    source.getX(),
                    source.getY(),
                    destination.getX(),
                    destination.getY()
            );

            line.setStroke(
                    isHighlighted
                            ? Color.web("#22C55E")
                            : Color.web("#64748B")
            );

            line.setStrokeWidth(isHighlighted ? 5 : 2);

            getChildren().add(line);

            // Draw edge weight
            double midX = (source.getX() + destination.getX()) / 2;
            double midY = (source.getY() + destination.getY()) / 2;

            Text weightLabel = new Text(
                    formatWeight(edge.getWeight())
            );

            weightLabel.setFont(Font.font(
                    "Arial",
                    FontWeight.BOLD,
                    12
            ));

            weightLabel.setFill(Color.web("#FBBF24"));
            weightLabel.setX(midX + 5);
            weightLabel.setY(midY - 5);

            getChildren().add(weightLabel);
        }

        // Draw nodes after edges
        for (Node node : graph.getNodes()) {

            Point2D position = positions.get(node);

            if (position == null) {
                continue;
            }

            Circle circle = new Circle(
                    position.getX(),
                    position.getY(),
                    NODE_RADIUS
            );

            if (node.getName().equals(originCity)) {
                circle.setFill(Color.web("#2563EB"));
            } else if (node.getName().equals(destinationCity)) {
                circle.setFill(Color.web("#F59E0B"));
            } else if (shortestPath.contains(node)) {
                circle.setFill(Color.web("#22C55E"));
            } else {
                circle.setFill(Color.web("#2563EB"));
            }

            circle.setStroke(Color.web("#93C5FD"));
            circle.setStrokeWidth(2);

            Text nodeLabel = new Text(node.getId());

            nodeLabel.setFont(Font.font(
                    "Arial",
                    FontWeight.BOLD,
                    13
            ));

            nodeLabel.setFill(Color.WHITE);

            nodeLabel.setX(
                    position.getX()
                            - nodeLabel.getLayoutBounds().getWidth() / 2
            );

            nodeLabel.setY(
                    position.getY()
                            + nodeLabel.getLayoutBounds().getHeight() / 4
            );

            getChildren().addAll(circle, nodeLabel);
        }
    }

    private String getEdgeKey(Node first, Node second) {

        String firstId = first.getId();
        String secondId = second.getId();

        return firstId.compareTo(secondId) < 0
                ? firstId + "-" + secondId
                : secondId + "-" + firstId;
    }

    private Map<Node, Point2D> calculatePositions(
            double width,
            double height
    ) {
        Map<Node, Point2D> positions = new HashMap<>();

        Map<String, Point2D> layout = graph.getNodes().size() == 5
                ? getFiveNodeLayout()
                : getEighteenNodeLayout();

        double availableWidth = width - (PADDING * 2);
        double availableHeight = height - (PADDING * 2);

        for (Node node : graph.getNodes()) {

            Point2D normalizedPosition = layout.get(node.getId());

            if (normalizedPosition == null) {
                continue;
            }

            double x = PADDING
                    + normalizedPosition.getX() * availableWidth;

            double y = PADDING
                    + normalizedPosition.getY() * availableHeight;

            positions.put(node, new Point2D(x, y));
        }

        return positions;
    }

    private Map<String, Point2D> getFiveNodeLayout() {
        return Map.of(
                "1", new Point2D(0.05, 0.48),
                "2", new Point2D(0.48, 0.05),
                "3", new Point2D(0.95, 0.48),
                "4", new Point2D(0.28, 0.95),
                "5", new Point2D(0.72, 0.95)
        );
    }

    private Map<String, Point2D> getEighteenNodeLayout() {
        return Map.ofEntries(
                Map.entry("1", new Point2D(0.02, 0.48)),
                Map.entry("2", new Point2D(0.08, 0.23)),
                Map.entry("3", new Point2D(0.34, 0.16)),
                Map.entry("4", new Point2D(0.61, 0.12)),
                Map.entry("5", new Point2D(0.89, 0.33)),
                Map.entry("6", new Point2D(0.90, 0.12)),
                Map.entry("7", new Point2D(0.98, 0.02)),
                Map.entry("8", new Point2D(0.28, 0.53)),
                Map.entry("9", new Point2D(0.52, 0.42)),
                Map.entry("10", new Point2D(0.76, 0.48)),
                Map.entry("11", new Point2D(0.94, 0.47)),
                Map.entry("12", new Point2D(0.14, 0.82)),
                Map.entry("13", new Point2D(0.43, 0.82)),
                Map.entry("14", new Point2D(0.67, 0.84)),
                Map.entry("15", new Point2D(0.83, 0.68)),
                Map.entry("16", new Point2D(0.52, 0.98)),
                Map.entry("17", new Point2D(0.79, 0.94)),
                Map.entry("18", new Point2D(0.98, 0.91))
        );
    }

    private String formatWeight(double weight) {
        if (weight == Math.floor(weight)) {
            return String.valueOf((int) weight);
        }

        return String.valueOf(weight);
    }
}
