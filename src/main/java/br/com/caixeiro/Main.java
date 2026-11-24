package br.com.caixeiro;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        // Título da aplicação
        Label title = new Label("Correios — Central de Rotas");
        title.setStyle("""
                -fx-font-size: 28px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        // Descrição do projeto
        Label subtitle = new Label(
                "Simulador de Dijkstra e Caixeiro Viajante"
        );

        subtitle.setStyle("""
                -fx-font-size: 16px;
                -fx-text-fill: #94A3B8;
                """);

        // Botão inicial
        Button startButton = new Button("Iniciar simulador");

        startButton.setStyle("""
                -fx-background-color: #2563EB;
                -fx-text-fill: white;
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-padding: 12 24;
                -fx-background-radius: 8;
                """);

        // Ação do botão
        startButton.setOnAction(event -> {
            System.out.println("Simulador iniciado!");
        });

        // Organiza os elementos verticalmente
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #101A2B;");

        layout.getChildren().addAll(
                title,
                subtitle,
                startButton
        );

        // Cria a cena
        Scene scene = new Scene(layout, 900, 600);

        // Configura a janela
        stage.setTitle("Simulador de Rotas Inteligentes");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
