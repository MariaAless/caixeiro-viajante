package br.com.caixeiro.view;

import  br.com.caixeiro.controller.DashboardController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardView {
    private final BorderPane root;

    public DashboardView() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #101A2B;");

        Label title = new Label("Correios — Central de Rotas");
        title.setStyle("""
                -fx-font-size: 28px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label subtitle = new Label(
                "Simulador de Dijkstra e Caixeiro Viajante"
        );

        subtitle.setStyle("""
                -fx-font-size: 15px;
                -fx-text-fill: #94A3B8;
                """);

        Label description = new Label("""
                Explore grafos, compare algoritmos de caminhos
                e visualize rotas de entrega em um ambiente 3D.
                """);

        description.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #CBD5E1;
                """);

        Button startButton = new Button("Iniciar simulador");

        startButton.setStyle("""
                -fx-background-color: #2563EB;
                -fx-text-fill: white;
                -fx-font-size: 15px;
                -fx-font-weight: bold;
                -fx-padding: 14 28;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                """);

        // Controller responsável pela ação do botão
        DashboardController controller = new DashboardController();
        controller.configureStartButton(startButton);

        VBox content = new VBox(
                18,
                title,
                subtitle,
                description,
                startButton
        );

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));

        root.setCenter(content);
    }

    public Parent getRoot() {
        return root;
    }
}
