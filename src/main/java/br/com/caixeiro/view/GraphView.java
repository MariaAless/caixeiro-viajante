package br.com.caixeiro.view;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Edge;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import javafx.animation.*;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class GraphView extends Pane {

    private static final double NODE_RADIUS = 18;
    private static final double PADDING = 85;

    private String originCity;
    private String destinationCity;

    private Graph graph;

    private List<Node> shortestPath = List.of();

    private Timeline truckAnimation;
    private Animation arrivalAnimation;
    private PostalTruckView postalTruck;

    private final Pane graphLayer = new Pane();
    private final Pane truckLayer = new Pane();

    public GraphView(Graph graph) {
        this.graph = graph;

        setMinSize(300, 300);
        setPrefSize(600, 500);

        setStyle("-fx-background-color: #101A2B;");

        graphLayer.setMouseTransparent(true);
        truckLayer.setMouseTransparent(true);
        truckLayer.setPickOnBounds(false);

        graphLayer.prefWidthProperty().bind(widthProperty());
        graphLayer.prefHeightProperty().bind(heightProperty());
        truckLayer.prefWidthProperty().bind(widthProperty());
        truckLayer.prefHeightProperty().bind(heightProperty());

        // graphLayer embaixo, truckLayer em cima (ordem de inserção)
        getChildren().addAll(graphLayer, truckLayer);

        widthProperty().addListener((obs, oldV, newV) -> render());
        heightProperty().addListener((obs, oldV, newV) -> render());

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
        graphLayer.getChildren().clear();

        double width = getWidth();
        double height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        Map<String, Point2D> positions =
                calculatePositions(width, height);

        Set<String> pathIds = new HashSet<>();

        for (Node pathNode : shortestPath) {
            pathIds.add(pathNode.getId());
        }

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

            Point2D source = positions.get(edge.getSource().getId());
            Point2D destination = positions.get(edge.getDestination().getId());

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

            graphLayer.getChildren().add(line);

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

            graphLayer.getChildren().add(weightLabel);
        }

        // Draw nodes after edges
        for (Node node : graph.getNodes()) {

            Point2D position = positions.get(node.getId());

            if (position == null) {
                continue;
            }

            Circle circle = new Circle(
                    position.getX(),
                    position.getY(),
                    NODE_RADIUS
            );

            if (node.getName().equals(originCity)) {
                circle.setFill(Color.web("#00D6B9"));
            } else if (node.getName().equals(destinationCity)) {
                circle.setFill(Color.web("#F59E0B"));
            } else if (pathIds.contains(node.getId())) {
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

            graphLayer.getChildren().addAll(circle, nodeLabel);
        }

    }

    private String getEdgeKey(Node first, Node second) {

        String firstId = first.getId();
        String secondId = second.getId();

        return firstId.compareTo(secondId) < 0
                ? firstId + "-" + secondId
                : secondId + "-" + firstId;
    }

    private Map<String, Point2D> calculatePositions(
            double width,
            double height
    ) {
        Map<String, Point2D> positions = new HashMap<>();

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

            positions.put(node.getId(), new Point2D(x, y));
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


    // ANIMAÇÃO DO CAMINHÃO DOS CORREIOS


    public void animateRoute(List<Node> route) {

        stopTruckAnimation();

        if (route == null || route.isEmpty()) {
            return;
        }

        Map<String, Point2D> positions =
                calculatePositions(getWidth(), getHeight());

        Point2D initialPosition = positions.get(route.get(0).getId());

        System.out.println("[TRUCK] rota size=" + route.size()
                + " | largura=" + getWidth() + " altura=" + getHeight()
                + " | pos inicial=" + initialPosition);

        if (initialPosition == null) {
            System.out.println("[TRUCK] ERRO: primeiro no da rota nao esta em positions");
            return;
        }

        postalTruck = new PostalTruckView();

        double truckXOffset = 30;
        double truckYOffset = -26;

        postalTruck.setLayoutX(initialPosition.getX() + truckXOffset);
        postalTruck.setLayoutY(initialPosition.getY() + truckYOffset);

        // Adiciona o caminhão à camada dedicada
        truckLayer.getChildren().add(postalTruck);
        postalTruck.toFront();

        if (route.size() < 2) {
            return;
        }

        truckAnimation = new Timeline();
        truckAnimation.getKeyFrames().add(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(postalTruck.layoutXProperty(), initialPosition.getX() + truckXOffset),
                        new KeyValue(postalTruck.layoutYProperty(), initialPosition.getY() + truckYOffset)
                )
        );

        double durationPerEdge = 1200;

        for (int i = 1; i < route.size(); i++) {

            Point2D position = positions.get(route.get(i).getId());

            if (position == null) {
                System.out.println("[TRUCK] ERRO: no sem posicao: " + route.get(i).getName());
                stopTruckAnimation();
                return;
            }

            truckAnimation.getKeyFrames().add(
                    new KeyFrame(
                            Duration.millis(i * durationPerEdge),
                            new KeyValue(postalTruck.layoutXProperty(), position.getX() + truckXOffset),
                            new KeyValue(postalTruck.layoutYProperty(), position.getY() + truckYOffset)
                    )
            );
        }

        Point2D destinationPosition =
                positions.get(route.get(route.size() - 1).getId());

        // Rota fechada = circuito do caixeiro-viajante
        boolean isCircuit = route.size() > 2
                && route.get(0).getId()
                .equals(route.get(route.size() - 1).getId());

        truckAnimation.setOnFinished(event ->
                playArrivalAnimation(destinationPosition, isCircuit)
        );

        truckAnimation.playFromStart();
    }
    private void playArrivalAnimation(Point2D center, boolean isCircuit) {

        if (center == null || postalTruck == null) {
            return;
        }

        ParallelTransition arrival = new ParallelTransition();

        // 1) Ondas de pulso no destino
        for (int i = 0; i < 3; i++) {

            Circle ring = new Circle(
                    center.getX(),
                    center.getY(),
                    NODE_RADIUS
            );

            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(Color.web("#FFD400"));
            ring.setStrokeWidth(5);
            ring.setMouseTransparent(true);

            truckLayer.getChildren().add(ring);

            ScaleTransition grow =
                    new ScaleTransition(Duration.millis(1400), ring);
            grow.setFromX(1);
            grow.setFromY(1);
            grow.setToX(4.5);
            grow.setToY(4.5);
            grow.setInterpolator(Interpolator.EASE_OUT);

            FadeTransition fade =
                    new FadeTransition(Duration.millis(1400), ring);
            fade.setFromValue(0.9);
            fade.setToValue(0);

            ParallelTransition wave = new ParallelTransition(grow, fade);
            wave.setDelay(Duration.millis(i * 350L));

            arrival.getChildren().add(wave);
        }

        // 2) Pulinhos do caminhão
        ScaleTransition bounce =
                new ScaleTransition(Duration.millis(240), postalTruck);
        bounce.setFromX(1);
        bounce.setFromY(1);
        bounce.setToX(1.4);
        bounce.setToY(1.4);
        bounce.setCycleCount(6);
        bounce.setAutoReverse(true);

        arrival.getChildren().add(bounce);

        // 3) Mensagem flutuante
        Text message = new Text(
                isCircuit ? "CIRCUITO CONCLUÍDO!" : "ENTREGUE!"
        );

        message.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        message.setFill(Color.web("#FFD400"));
        message.setMouseTransparent(true);
        message.setOpacity(0);

        double messageWidth = message.getLayoutBounds().getWidth();

        // Se o nó está muito no topo, a mensagem aparece embaixo
        boolean above = center.getY() > 100;

        double messageX = Math.max(
                5,
                Math.min(
                        getWidth() - messageWidth - 5,
                        center.getX() - messageWidth / 2
                )
        );

        message.setX(messageX);
        message.setY(
                above
                        ? center.getY() - NODE_RADIUS - 18
                        : center.getY() + NODE_RADIUS + 32
        );

        truckLayer.getChildren().add(message);

        FadeTransition messageIn =
                new FadeTransition(Duration.millis(300), message);
        messageIn.setFromValue(0);
        messageIn.setToValue(1);

        TranslateTransition messageMove =
                new TranslateTransition(Duration.millis(2200), message);
        messageMove.setByY(above ? -40 : 40);

        FadeTransition messageOut =
                new FadeTransition(Duration.millis(500), message);
        messageOut.setDelay(Duration.millis(1700));
        messageOut.setFromValue(1);
        messageOut.setToValue(0);

        arrival.getChildren().addAll(messageIn, messageMove, messageOut);

        // Ao terminar, remove os efeitos e mantém só o caminhão
        arrival.setOnFinished(event -> {
            truckLayer.getChildren().removeIf(
                    child -> child != postalTruck
            );
            arrivalAnimation = null;
        });

        arrivalAnimation = arrival;
        arrival.play();
    }

    public void stopTruckAnimation() {

        if (truckAnimation != null) {
            truckAnimation.stop();
            truckAnimation = null;
        }

        if (arrivalAnimation != null) {
            arrivalAnimation.stop();
            arrivalAnimation = null;
        }

        // A camada só contém o caminhão e os efeitos de chegada
        truckLayer.getChildren().clear();
        postalTruck = null;
    }
}
