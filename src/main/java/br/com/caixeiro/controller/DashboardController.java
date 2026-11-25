package br.com.caixeiro.controller;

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
            GraphView graphView
    ) {

        graphComboBox.setOnAction(event -> {

            String selectedGraph = graphComboBox.getValue();

            switch (selectedGraph) {

                case "Grafo com 5 cidades" ->
                        graphView.updateGraph(
                                GraphFactory.createFiveNodeGraph()
                        );

                case "Grafo com 18 cidades" ->
                        graphView.updateGraph(
                                GraphFactory.createEighteenNodeGraph()
                        );

            }

        });

    }
}
