
package br.com.caixeiro.view;

import br.com.caixeiro.controller.DashboardController;
import br.com.caixeiro.service.GraphFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Separator;

public class DashboardView {
    private final BorderPane root;

    public DashboardView() {

        root = new BorderPane();
        root.setMinWidth(1100);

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

        // ===== LEFT: Painel de algoritmos =====

        Label sidebarTitle = new Label("Configurações");
        Label graphLabel = new Label("Grafo");

        graphLabel.setStyle("""
                -fx-text-fill: #CBD5E1;
                -fx-font-size: 13px;
                """);

        ComboBox<String> graphComboBox = new ComboBox<>();

        graphComboBox.getItems().addAll(
                "Grafo com 5 cidades",
                "Grafo com 18 cidades"
        );

        graphComboBox.setPromptText("Selecione um grafo");
        graphComboBox.setMaxWidth(Double.MAX_VALUE);

        graphComboBox.getSelectionModel().selectFirst();

        sidebarTitle.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label algorithmLabel = new Label("Algoritmo");
        algorithmLabel.setStyle("""
                -fx-text-fill: #CBD5E1;
                -fx-font-size: 13px;
                """);

        ComboBox<String> algorithmComboBox = new ComboBox<>();

        algorithmComboBox.getItems().addAll(
                "Dijkstra",
                "Força Bruta (Caixeiro-Viajante)"
        );

        algorithmComboBox.getSelectionModel().selectFirst();
        algorithmComboBox.setPromptText("Selecione um algoritmo");
        algorithmComboBox.setMaxWidth(Double.MAX_VALUE);

        Label originLabel = new Label("Cidade de origem");
        originLabel.setStyle("""
                -fx-text-fill: #CBD5E1;
                -fx-font-size: 13px;
                """);

        ComboBox<String> originComboBox = new ComboBox<>();
        originComboBox.setPromptText("Selecione a origem");
        originComboBox.setMaxWidth(Double.MAX_VALUE);

        Label destinationLabel = new Label("Cidade de destino");
        destinationLabel.setStyle("""
                -fx-text-fill: #CBD5E1;
                -fx-font-size: 13px;
                """);

        ComboBox<String> destinationComboBox = new ComboBox<>();
        destinationComboBox.setPromptText("Selecione o destino");
        destinationComboBox.setMaxWidth(Double.MAX_VALUE);
        destinationComboBox.setDisable(false);

        Separator separator = new Separator();

        VBox sidebar = new VBox(
                12,
                sidebarTitle,
                separator,
                graphLabel,
                graphComboBox,
                algorithmLabel,
                algorithmComboBox,
                originLabel,
                originComboBox,
                destinationLabel,
                destinationComboBox
        );

        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        sidebar.setStyle("""
                -fx-background-color: #172438;
                -fx-border-color: #26364D;
                -fx-border-width: 0 1 0 0;
                """);

        root.setLeft(sidebar);

        // ===== RIGHT: Painel de resultados =====

        Label resultsTitle = new Label("Resultados");
        resultsTitle.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label distanceLabel = new Label("Distância total");
        distanceLabel.setStyle("""
                -fx-font-size: 13px;
                -fx-text-fill: #CBD5E1;
                """);

        Label distanceValue = new Label("-- km");
        distanceValue.setStyle("""
                -fx-font-size: 22px;
                -fx-font-weight: bold;
                -fx-text-fill: #60A5FA;
                """);

        Label citiesLabel = new Label("Cidades visitadas");
        citiesLabel.setStyle("""
                -fx-font-size: 13px;
                -fx-text-fill: #CBD5E1;
                """);

        Label citiesValue = new Label("--");
        citiesValue.setStyle("""
                -fx-font-size: 16px;
                -fx-text-fill: #F1F5F9;
                """);

        Label pathLabel = new Label("Caminho encontrado");
        pathLabel.setStyle("""
                -fx-font-size: 13px;
                -fx-text-fill: #CBD5E1;
                """);

        Label pathValue = new Label("Aguardando execução");
        pathValue.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #94A3B8;
                """);

        pathValue.setWrapText(true);
        pathValue.setMaxWidth(Double.MAX_VALUE);

        VBox resultsPanel = new VBox(
                12,
                resultsTitle,
                new Separator(),
                distanceLabel,
                distanceValue,
                new Separator(),
                citiesLabel,
                citiesValue,
                new Separator(),
                pathLabel,
                pathValue
        );

        resultsPanel.setPadding(new Insets(20));
        resultsPanel.setPrefWidth(280);
        resultsPanel.setMinWidth(280);
        resultsPanel.setStyle("""
                -fx-background-color: #172438;
                -fx-border-color: #26364D;
                -fx-border-width: 0 0 0 1;
                """);

        root.setRight(resultsPanel);

        // ===== BOTTOM: Controles da simulação =====

        Button runButton = new Button("Executar simulação");
        runButton.setStyle("""
                -fx-background-color: #2563EB;
                -fx-text-fill: white;
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-padding: 10 18;
                -fx-background-radius: 6;
                -fx-cursor: hand;
                """);

        Button clearButton = new Button("Limpar simulação");
        clearButton.setStyle("""
                -fx-background-color: #334155;
                -fx-text-fill: #F1F5F9;
                -fx-font-size: 13px;
                -fx-padding: 10 18;
                -fx-background-radius: 6;
                -fx-cursor: hand;
                """);

        Label simulationStatus = new Label("Status: aguardando execução");
        simulationStatus.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #94A3B8;
                """);

        HBox bottomControls = new HBox(
                12,
                runButton,
                clearButton,
                simulationStatus
        );

        bottomControls.setAlignment(Pos.CENTER_LEFT);
        bottomControls.setPadding(new Insets(15, 20, 15, 20));
        bottomControls.setStyle("""
                -fx-background-color: #172438;
                -fx-border-color: #26364D;
                -fx-border-width: 1 0 0 0;
                """);

        root.setBottom(bottomControls);

        // ===== CENTER: Área principal =====

        Label graphTitle = new Label("Área de visualização do grafo");

        graphTitle.setStyle("""
                -fx-font-size: 22px;
                -fx-font-weight: bold;
                -fx-text-fill: #F1F5F9;
                """);

        Label graphDescription = new Label(
                "Visualização das cidades e suas conexões."
        );

        graphDescription.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #94A3B8;
                """);

        GraphView graphView = new GraphView(
                GraphFactory.createFiveNodeGraph()
        );

        VBox.setVgrow(graphView, Priority.ALWAYS);



        DashboardController controller = new DashboardController();


        controller.configureGraphSelection(
                graphComboBox,
                originComboBox,
                destinationComboBox,
                graphView
        );

        controller.configureAlgorithmSelection(
                algorithmComboBox,
                destinationComboBox
        );

        controller.configureSimulationExecution(
                runButton,
                algorithmComboBox,
                graphComboBox,
                originComboBox,
                destinationComboBox,
                distanceValue,
                citiesValue,
                pathValue,
                simulationStatus,
                graphView
        );

        controller.configureClearButton(
                clearButton,
                distanceValue,
                citiesValue,
                pathValue,
                simulationStatus,
                graphView
        );

        VBox centerContent = new VBox(
                12,
                graphTitle,
                graphDescription,
                graphView

        );

        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(20));

        VBox.setVgrow(graphView, Priority.ALWAYS);

        StackPane graphArea = new StackPane(centerContent);
        graphArea.setPadding(new Insets(10));
        graphArea.setStyle("-fx-background-color: #101A2B;");

        root.setCenter(graphArea);

    }

    public Parent getRoot() {
        return root;
    }
}
