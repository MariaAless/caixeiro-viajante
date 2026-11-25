package br.com.caixeiro.view;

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
import java.util.Map;


public class GraphView extends Pane {
    private static final double NODE_RADIUS = 18;

    private final Graph graph;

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

    private void render() {
        getChildren().clear();

        double width = getWidth();
        double height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        double centerX = width / 2;
        double centerY = height / 2;

        double radius = Math.min(width, height) * 0.38;

        Map<Node, Point2D> positions = new HashMap<>();

        int totalNodes = graph.getNodes().size();

        // Calculate the position of each node

        for (int i = 0; i < totalNodes; i++) {
            Node node = graph.getNodes().get(i);

            double angle = (2 * Math.PI * i / totalNodes)
                    - Math.PI / 2;

            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);

            positions.put(node, new Point2D(x, y));
        }

        // Draw edges before nodes

        for (Edge edge : graph.getEdges()) {
            Point2D source = positions.get(edge.getSource());
            Point2D destination = positions.get(edge.getDestination());

            if (source == null || destination == null) {
                continue;
            }

            Line line = new Line(
                    source.getX(),
                    source.getY(),
                    destination.getX(),
                    destination.getY()
            );

            line.setStroke(Color.web("#64748B"));
            line.setStrokeWidth(2);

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

            Circle circle = new Circle(
                    position.getX(),
                    position.getY(),
                    NODE_RADIUS
            );

            circle.setFill(Color.web("#2563EB"));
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
                    position.getX() - nodeLabel.getLayoutBounds().getWidth() / 2
            );

            nodeLabel.setY(
                    position.getY() + nodeLabel.getLayoutBounds().getHeight() / 4
            );

            getChildren().addAll(circle, nodeLabel);
        }
    }

    private String formatWeight(double weight) {
        if (weight == Math.floor(weight)) {
            return String.valueOf((int) weight);
        }

        return String.valueOf(weight);
    }
}
