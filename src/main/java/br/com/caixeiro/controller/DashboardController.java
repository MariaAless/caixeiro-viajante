package br.com.caixeiro.controller;

import javafx.scene.control.Button;

public class DashboardController {
    public void configureStartButton(Button button) {

        button.setOnAction(event -> {
            System.out.println("Simulador iniciado!");
        });

    }
}
