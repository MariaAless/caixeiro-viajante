
package br.com.caixeiro.view;

import br.com.caixeiro.controller.DashboardController;
import br.com.caixeiro.service.GraphFactory;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class DashboardView {

    private final BorderPane root;

    public DashboardView() {

        root = new BorderPane();
        root.setMinWidth(1100);
        root.setStyle("-fx-background-color: #101522;");

        // ===== TOP: Cabeçalho =====

        Label title = new Label("NEXO POSTAL");

        title.setStyle("""
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #FFD400;
                """);

        Label subtitle = new Label(
                "CENTRAL DE DISTRIBUIÇÃO  /  INTELIGÊNCIA DE ROTAS"
        );

        subtitle.setStyle("""
                -fx-font-size: 10px;
                -fx-font-weight: bold;
                -fx-text-fill: #94A3B8;
                """);

        VBox headerText = new VBox(5, title, subtitle);

        Label systemStatus = new Label("● SISTEMA OPERACIONAL");

        systemStatus.setStyle("""
                -fx-font-size: 10px;
                -fx-font-weight: bold;
                -fx-text-fill: #00D6B9;
                -fx-border-color: #00D6B9;
                -fx-border-radius: 4;
                -fx-padding: 7 10;
                """);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(
                headerText,
                headerSpacer,
                systemStatus
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));

        header.setStyle("""
                -fx-background-color: #19263D;
                -fx-border-color: #FFD400;
                -fx-border-width: 0 0 2 0;
                """);

        root.setTop(header);

        // ===== LEFT: Painel de controle =====

        Label sidebarTitle = new Label("PAINEL DE CONTROLE");

        sidebarTitle.setStyle("""
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-text-fill: #F8FAFC;
                """);

        Label graphLabel = createFieldLabel("Grafo");

        ComboBox<String> graphComboBox = new ComboBox<>();

        graphComboBox.getItems().addAll(
                "Grafo com 5 cidades",
                "Grafo com 18 cidades"
        );

        graphComboBox.setPromptText("Selecione um grafo");
        graphComboBox.setMaxWidth(Double.MAX_VALUE);
        graphComboBox.getSelectionModel().selectFirst();

        styleComboBox(graphComboBox);

        Label algorithmLabel = createFieldLabel("Algoritmo");

        ComboBox<String> algorithmComboBox = new ComboBox<>();

        algorithmComboBox.getItems().addAll(
                "Dijkstra",
                "Força Bruta (Caixeiro-Viajante)"
        );

        algorithmComboBox.getSelectionModel().selectFirst();
        algorithmComboBox.setPromptText("Selecione um algoritmo");
        algorithmComboBox.setMaxWidth(Double.MAX_VALUE);

        styleComboBox(algorithmComboBox);

        Label algorithmNotice = new Label();

        algorithmNotice.setStyle("""
                -fx-font-size: 11px;
                -fx-text-fill: #FBBF24;
                """);

        algorithmNotice.setWrapText(true);
        algorithmNotice.setMaxWidth(Double.MAX_VALUE);
        algorithmNotice.setVisible(false);
        algorithmNotice.setManaged(false);

        Label originLabel = createFieldLabel("Cidade de origem");

        ComboBox<String> originComboBox = new ComboBox<>();

        originComboBox.setPromptText("Selecione a origem");
        originComboBox.setMaxWidth(Double.MAX_VALUE);

        styleComboBox(originComboBox);

        Label destinationLabel = createFieldLabel("Cidade de destino");

        ComboBox<String> destinationComboBox = new ComboBox<>();

        destinationComboBox.setPromptText("Selecione o destino");
        destinationComboBox.setMaxWidth(Double.MAX_VALUE);

        styleComboBox(destinationComboBox);

        Separator sidebarSeparator = new Separator();

        VBox sidebar = new VBox(
                12,
                sidebarTitle,
                sidebarSeparator,
                graphLabel,
                graphComboBox,
                algorithmLabel,
                algorithmComboBox,
                algorithmNotice,
                originLabel,
                originComboBox,
                destinationLabel,
                destinationComboBox
        );

        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);

        sidebar.setStyle("""
                -fx-background-color: #19263D;
                -fx-border-color: #293B55;
                -fx-border-width: 0 1 0 0;
                """);

        root.setLeft(sidebar);

        // ===== RIGHT: Painel de resultados =====

        Label resultsTitle = new Label("DADOS DA ROTA");

        resultsTitle.setStyle("""
                -fx-font-size: 14px;
                -fx-font-weight: bold;
                -fx-text-fill: #F8FAFC;
                """);

        Label distanceLabel = createResultLabel("DISTÂNCIA TOTAL");

        Label distanceValue = new Label("-- km");

        distanceValue.setStyle("""
                -fx-font-size: 23px;
                -fx-font-weight: bold;
                -fx-text-fill: #FFD400;
                """);

        Label citiesLabel = createResultLabel("CIDADES VISITADAS");

        Label citiesValue = new Label("--");

        citiesValue.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #00D6B9;
                """);

        Label pathLabel = createResultLabel("CAMINHO ENCONTRADO");

        Label pathValue = new Label("Aguardando execução");

        pathValue.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #CBD5E1;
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
                -fx-background-color: #19263D;
                -fx-border-color: #293B55;
                -fx-border-width: 0 0 0 1;
                """);

        root.setRight(resultsPanel);

        // ===== BOTTOM: Controles da simulação =====

        Button runButton = new Button("▶  EXECUTAR SIMULAÇÃO");

        styleActionButton(
                runButton,
                "#FFD400",
                "#FFE44D",
                "#D9B500",
                "#101522"
        );

        Button clearButton = new Button("LIMPAR");

        styleActionButton(
                clearButton,
                "#293B55",
                "#3B5475",
                "#1E2D43",
                "#F8FAFC"
        );

        Label simulationStatus = new Label(
                "Status: aguardando execução"
        );

        simulationStatus.setStyle("""
                -fx-font-size: 11px;
                -fx-text-fill: #94A3B8;
                """);

        HBox bottomControls = new HBox(
                12,
                runButton,
                clearButton,
                simulationStatus
        );

        bottomControls.setAlignment(Pos.CENTER_LEFT);
        bottomControls.setPadding(new Insets(12, 20, 12, 20));

        bottomControls.setStyle("""
                -fx-background-color: #19263D;
                -fx-border-color: #293B55;
                -fx-border-width: 1 0 0 0;
                """);

        root.setBottom(bottomControls);

        // ===== CENTER: Área de visualização =====

        Label graphTitle = new Label("REDE DE DISTRIBUIÇÃO");

        graphTitle.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #F8FAFC;
                """);

        Label graphDescription = new Label(
                "Mapa de conexões entre unidades e centros de distribuição."
        );

        graphDescription.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #94A3B8;
                """);

        GraphView graphView = new GraphView(
                GraphFactory.createFiveNodeGraph()
        );

        VBox centerContent = new VBox(
                12,
                graphTitle,
                graphDescription,
                graphView
        );

        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(15));

        VBox.setVgrow(graphView, Priority.ALWAYS);

        StackPane graphArea = new StackPane(centerContent);

        graphArea.setPadding(new Insets(10));
        graphArea.setStyle("-fx-background-color: #101522;");

        root.setCenter(graphArea);

        // ===== CONTROLLER =====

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

        controller.configureAlgorithmAvailability(
                graphComboBox,
                algorithmComboBox,
                algorithmNotice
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
    }

    // ===== ESTILIZAÇÃO DOS CAMPOS =====

    private void styleComboBox(ComboBox<String> comboBox) {

        Runnable updateStyle = () -> {

            if (comboBox.isDisabled()) {

                comboBox.setStyle("""
                        -fx-background-color: #1B2B42;
                        -fx-border-color: #293B55;
                        -fx-border-radius: 4;
                        -fx-background-radius: 4;
                        -fx-font-size: 12px;
                        -fx-opacity: 0.75;
                        """);

            } else if (comboBox.isFocused()) {

                comboBox.setStyle("""
                        -fx-background-color: #243B5A;
                        -fx-border-color: #60A5FA;
                        -fx-border-radius: 4;
                        -fx-background-radius: 4;
                        -fx-font-size: 12px;
                        """);

            } else if (comboBox.isHover()) {

                comboBox.setStyle("""
                        -fx-background-color: #2B4567;
                        -fx-border-color: #60A5FA;
                        -fx-border-radius: 4;
                        -fx-background-radius: 4;
                        -fx-font-size: 12px;
                        """);

            } else {

                comboBox.setStyle("""
                        -fx-background-color: #243B5A;
                        -fx-border-color: #3B506B;
                        -fx-border-radius: 4;
                        -fx-background-radius: 4;
                        -fx-font-size: 12px;
                        """);
            }
        };

        // Texto da opção selecionada
        comboBox.setButtonCell(new ListCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                setText(empty || item == null
                        ? comboBox.getPromptText()
                        : item);

                setTextFill(Color.web(
                        comboBox.isDisabled()
                                ? "#64748B"
                                : empty ? "#94A3B8" : "#F8FAFC"
                ));

                setStyle("-fx-background-color: transparent;");
            }
        });

        // Opções disponíveis no menu
        comboBox.setCellFactory(listView -> new ListCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                setText(empty ? null : item);
                setTextFill(Color.web("#F8FAFC"));

                setStyle("""
                        -fx-background-color: #243B5A;
                        -fx-padding: 8 10;
                        """);

                setOnMouseEntered(event -> setStyle("""
                        -fx-background-color: #345579;
                        -fx-padding: 8 10;
                        """));

                setOnMouseExited(event -> setStyle("""
                        -fx-background-color: #243B5A;
                        -fx-padding: 8 10;
                        """));
            }
        });

        comboBox.hoverProperty().addListener(
                (observable, oldValue, newValue) -> updateStyle.run()
        );

        comboBox.focusedProperty().addListener(
                (observable, oldValue, newValue) -> updateStyle.run()
        );

        // CORREÇÃO: não chamar updateItem manualmente
        comboBox.disabledProperty().addListener(
                (observable, oldValue, newValue) -> updateStyle.run()
        );

        updateStyle.run();
    }

    // ===== MÉTODOS AUXILIARES =====

    private Label createFieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle("""
                -fx-text-fill: #AFC1D8;
                -fx-font-size: 12px;
                """);

        return label;
    }

    private Label createResultLabel(String text) {

        Label label = new Label(text);

        label.setStyle("""
                -fx-font-size: 9px;
                -fx-font-weight: bold;
                -fx-text-fill: #94A3B8;
                """);

        return label;
    }

    // ===== ESTILIZAÇÃO DOS BOTÕES =====

    private void styleActionButton(
            Button button,
            String normalColor,
            String hoverColor,
            String pressedColor,
            String textColor
    ) {

        Runnable updateStyle = () -> {

            String background = button.isDisabled()
                    ? "#293548"
                    : normalColor;

            button.setStyle("""
                    -fx-background-color: %s;
                    -fx-text-fill: %s;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                    -fx-padding: 10 16;
                    -fx-background-radius: 4;
                    -fx-cursor: hand;
                    -fx-opacity: %s;
                    """.formatted(
                    background,
                    textColor,
                    button.isDisabled() ? "0.55" : "1.0"
            ));
        };

        button.setOnMouseEntered(event -> {
            if (!button.isDisabled()) {
                button.setStyle(button.getStyle().replace(
                        normalColor, hoverColor
                ));
            }
        });

        button.setOnMouseExited(event -> updateStyle.run());

        button.setOnMousePressed(event -> {
            if (!button.isDisabled()) {
                button.setStyle(button.getStyle().replace(
                        hoverColor, pressedColor
                ));
            }
        });

        button.setOnMouseReleased(event -> {
            if (!button.isDisabled()) {
                button.setStyle(button.getStyle().replace(
                        pressedColor, hoverColor
                ));
            }
        });

        button.disabledProperty().addListener(
                (observable, oldValue, newValue) -> updateStyle.run()
        );

        updateStyle.run();
    }

    public Parent getRoot() {
        return root;
    }
}
