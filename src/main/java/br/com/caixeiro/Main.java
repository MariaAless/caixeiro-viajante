package br.com.caixeiro;

import br.com.caixeiro.view.DashboardView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        DashboardView dashboard = new DashboardView();

        Scene scene = new Scene(
                dashboard.getRoot(),
                1000,
                650
        );

        stage.setTitle("Simulador de Rotas Inteligentes");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
