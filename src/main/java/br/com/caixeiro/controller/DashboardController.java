
package br.com.caixeiro.controller;

import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.service.GraphFactory;
import br.com.caixeiro.view.GraphView;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;

public class DashboardController {

    public void configureStartButton(Button button) {

        button.setOnAction(event -> {
            System.out.println("Simulador iniciado!");
        });

    }

    public void configureGraphSelection(
            ComboBox<String> graphComboBox,
            ComboBox<String> originComboBox,
            ComboBox<String> destinationComboBox,
            GraphView graphView
    ) {

        graphComboBox.setOnAction(event -> {

            String selectedGraph = graphComboBox.getValue();

            if (selectedGraph == null) {
                return;
            }

            Graph graph = switch (selectedGraph) {

                case "Grafo com 5 cidades" ->
                        GraphFactory.createFiveNodeGraph();

                case "Grafo com 18 cidades" ->
                        GraphFactory.createEighteenNodeGraph();

                default -> null;
            };

            if (graph == null) {
                return;
            }

            // Atualiza a visualização do grafo
            graphView.updateGraph(graph);

            // Atualiza as cidades disponíveis
            loadCities(graph, originComboBox, destinationComboBox);

        });

        // Carrega as cidades do grafo selecionado inicialmente
        String selectedGraph = graphComboBox.getValue();

        if (selectedGraph != null) {

            Graph graph = switch (selectedGraph) {

                case "Grafo com 5 cidades" ->
                        GraphFactory.createFiveNodeGraph();

                case "Grafo com 18 cidades" ->
                        GraphFactory.createEighteenNodeGraph();

                default -> null;
            };

            if (graph != null) {
                loadCities(graph, originComboBox, destinationComboBox);
            }
        }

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

}
