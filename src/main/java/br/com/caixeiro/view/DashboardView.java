package br.com.caixeiro.view;

import br.com.caixeiro.controller.DashboardController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class DashboardView {
    private final BorderPane root;

    public DashboardView() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #101A2B;");

        // ===== TOP: Cabeçalho =====

        Label title = new Label("Correios — Central de Rotas");
        title.setStyle("""
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label subtitle = new Label(
                "Simulador de Dijkstra e Caixeiro Viajante"
        );

        subtitle.setStyle("""
                -fx-font-size: 13px;
                -fx-text-fill: #94A3B8;
                """);

        VBox headerText = new VBox(5, title, subtitle);

        HBox header = new HBox(headerText);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setStyle("""
                -fx-background-color: #172438;
                -fx-border-color: #26364D;
                -fx-border-width: 0 0 1 0;
                """);

        root.setTop(header);

        // ===== CENTER: Área principal =====

        Label graphTitle = new Label("Área de visualização do grafo");

        graphTitle.setStyle("""
                -fx-font-size: 22px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label graphDescription = new Label(
                "Aqui serão exibidas as cidades e suas conexões."
        );

        graphDescription.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #94A3B8;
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

        DashboardController controller = new DashboardController();
        controller.configureStartButton(startButton);

        VBox centerContent = new VBox(
                18,
                graphTitle,
                graphDescription,
                startButton
        );

        centerContent.setAlignment(Pos.CENTER);

        StackPane graphArea = new StackPane(centerContent);
        graphArea.setPadding(new Insets(30));
        graphArea.setStyle("-fx-background-color: #101A2B;");

        root.setCenter(graphArea);
    }

    public Parent getRoot() {
        return root;
    }
}
