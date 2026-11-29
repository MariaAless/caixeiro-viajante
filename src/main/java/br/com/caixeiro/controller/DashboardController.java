
package br.com.caixeiro.controller;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.service.DijkstraService;
import br.com.caixeiro.service.GraphFactory;
import br.com.caixeiro.view.GraphView;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.util.stream.Collectors;

public class DashboardController {

    private final DijkstraService dijkstraService = new DijkstraService();

    public void configureGraphSelection(
            ComboBox<String> graphComboBox,
            ComboBox<String> originComboBox,
            ComboBox<String> destinationComboBox,
            GraphView graphView
    ) {

        // Atualiza o destaque quando a origem for alterada
        originComboBox.setOnAction(originEvent -> {
            graphView.updateSelectedCities(
                    originComboBox.getValue(),
                    destinationComboBox.getValue()
            );
        });

        // Atualiza o destaque quando o destino for alterado
        destinationComboBox.setOnAction(destinationEvent -> {
            graphView.updateSelectedCities(
                    originComboBox.getValue(),
                    destinationComboBox.getValue()
            );
        });

        // Atualiza o grafo quando houver uma nova seleção
        graphComboBox.setOnAction(graphEvent -> {

            Graph graph = createGraph(graphComboBox.getValue());

            if (graph == null) {
                return;
            }

            graphView.updateGraph(graph);
            loadCities(graph, originComboBox, destinationComboBox);
            graphView.updateSelectedCities(null, null);
        });

        // Carrega as cidades do grafo selecionado inicialmente
        Graph graph = createGraph(graphComboBox.getValue());

        if (graph != null) {
            loadCities(graph, originComboBox, destinationComboBox);
            graphView.updateSelectedCities(null, null);
        }
    }

    public void configureDijkstraExecution(
            Button runButton,
            ComboBox<String> graphComboBox,
            ComboBox<String> originComboBox,
            ComboBox<String> destinationComboBox,
            Label distanceValue,
            Label citiesValue,
            Label pathValue,
            Label simulationStatus,
            GraphView graphView
    ) {

        runButton.setOnAction(event -> {

            // Remove o destaque da execução anterior
            graphView.highlightShortestPath(null);

            String originName = originComboBox.getValue();
            String destinationName = destinationComboBox.getValue();

            if (originName == null || destinationName == null) {
                simulationStatus.setText(
                        "Status: selecione a origem e o destino."
                );
                return;
            }

            Graph graph = createGraph(graphComboBox.getValue());

            if (graph == null) {
                simulationStatus.setText(
                        "Status: selecione um grafo válido."
                );
                return;
            }

            Node origin = findNode(graph, originName);
            Node destination = findNode(graph, destinationName);

            DijkstraResult result = dijkstraService.findShortestPath(
                    graph,
                    origin,
                    destination
            );

            if (!result.hasPath()) {
                distanceValue.setText("-- km");
                citiesValue.setText("0");
                pathValue.setText("Não existe caminho entre essas cidades.");
                simulationStatus.setText("Status: caminho não encontrado.");

                graphView.highlightShortestPath(null);
                return;
            }

            String path = result.getPath().stream()
                    .map(Node::getName)
                    .collect(Collectors.joining(" → "));

            distanceValue.setText(
                    formatDistance(result.getDistance()) + " km"
            );

            citiesValue.setText(
                    String.valueOf(result.getPath().size())
            );

            pathValue.setText(path);
            simulationStatus.setText(
                    "Status: menor caminho encontrado pelo Dijkstra."
            );

            // Envia o resultado para o grafo destacar o menor caminho
            graphView.highlightShortestPath(result);
        });
    }

    public void configureClearButton(
            Button clearButton,
            Label distanceValue,
            Label citiesValue,
            Label pathValue,
            Label simulationStatus,
            GraphView graphView
    ) {

        clearButton.setOnAction(event -> {
            distanceValue.setText("-- km");
            citiesValue.setText("--");
            pathValue.setText("Aguardando execução");
            simulationStatus.setText("Status: aguardando execução");

            // Remove o destaque do menor caminho
            graphView.highlightShortestPath(null);
        });
    }

    private Graph createGraph(String selectedGraph) {
        if (selectedGraph == null) {
            return null;
        }

        return switch (selectedGraph) {
            case "Grafo com 5 cidades" ->
                    GraphFactory.createFiveNodeGraph();

            case "Grafo com 18 cidades" ->
                    GraphFactory.createEighteenNodeGraph();

            default -> null;
        };
    }

    private Node findNode(Graph graph, String cityName) {
        return graph.getNodes().stream()
                .filter(node -> node.getName().equals(cityName))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Cidade não encontrada.")
                );
    }

    private void loadCities(
            Graph graph,
            ComboBox<String> originComboBox,
            ComboBox<String> destinationComboBox
    ) {
        originComboBox.getItems().clear();
        destinationComboBox.getItems().clear();

        for (Node node : graph.getNodes()) {
            String cityName = node.getName();

            originComboBox.getItems().add(cityName);
            destinationComboBox.getItems().add(cityName);
        }
    }

    private String formatDistance(double distance) {
        if (distance == Math.floor(distance)) {
            return String.valueOf((int) distance);
        }

        return String.valueOf(distance);
    }
}
