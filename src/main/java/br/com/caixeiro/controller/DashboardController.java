
package br.com.caixeiro.controller;

import br.com.caixeiro.model.DijkstraResult;
import br.com.caixeiro.model.Graph;
import br.com.caixeiro.model.Node;
import br.com.caixeiro.model.TspResult;
import br.com.caixeiro.service.BruteForceService;
import br.com.caixeiro.service.DijkstraService;
import br.com.caixeiro.service.GraphFactory;
import br.com.caixeiro.view.GraphView;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.util.stream.Collectors;
import java.util.List;

public class DashboardController {

    private static final String DIJKSTRA = "Dijkstra";

    private static final String BRUTE_FORCE =
            "Força Bruta (Caixeiro-Viajante)";

    private final DijkstraService dijkstraService =
            new DijkstraService();

    private final BruteForceService bruteForceService =
            new BruteForceService();

    // ==================================================
    // SELEÇÃO DO GRAFO E CARREGAMENTO DAS CIDADES
    // ==================================================

    public void configureGraphSelection(
            ComboBox<String> graphComboBox,
            ComboBox<String> originComboBox,
            ComboBox<String> destinationComboBox,
            GraphView graphView
    ) {

        // Atualiza o destaque quando a origem for alterada
        originComboBox.setOnAction(event -> {
            graphView.updateSelectedCities(
                    originComboBox.getValue(),
                    destinationComboBox.getValue()
            );
        });

        // Atualiza o destaque quando o destino for alterado
        destinationComboBox.setOnAction(event -> {
            graphView.updateSelectedCities(
                    originComboBox.getValue(),
                    destinationComboBox.getValue()
            );
        });

        // Atualiza o grafo quando houver uma nova seleção
        graphComboBox.setOnAction(event -> {

            Graph graph = createGraph(graphComboBox.getValue());

            if (graph == null) {
                return;
            }

            graphView.updateGraph(graph);

            loadCities(
                    graph,
                    originComboBox,
                    destinationComboBox
            );

            // Evita manter uma cidade do grafo anterior selecionada
            originComboBox.setValue(null);
            destinationComboBox.setValue(null);

            graphView.updateSelectedCities(null, null);
        });

        // Carrega as cidades do grafo selecionado inicialmente
        Graph graph = createGraph(graphComboBox.getValue());

        if (graph != null) {

            loadCities(
                    graph,
                    originComboBox,
                    destinationComboBox
            );

            graphView.updateSelectedCities(null, null);
        }
    }

    // ==================================================
    // SELEÇÃO DO ALGORITMO
    // ==================================================

    public void configureAlgorithmSelection(
            ComboBox<String> algorithmComboBox,
            ComboBox<String> destinationComboBox
    ) {

        algorithmComboBox.setOnAction(event -> {

            String selectedAlgorithm = algorithmComboBox.getValue();

            // Dijkstra precisa de origem e destino.
            // Caixeiro-Viajante precisa somente da origem.
            boolean isBruteForce = BRUTE_FORCE.equals(selectedAlgorithm);

            destinationComboBox.setDisable(isBruteForce);

            if (isBruteForce) {
                destinationComboBox.setValue(null);
            }
        });

        // Aplica a configuração inicial
        boolean isBruteForce =
                BRUTE_FORCE.equals(algorithmComboBox.getValue());

        destinationComboBox.setDisable(isBruteForce);
    }
    // ==================================================
    // DISPONIBILIDADE DA FORÇA BRUTA
    // ==================================================

    // Em grafos grandes a Força Bruta é inviável (n! permutações):
    // só o Dijkstra fica disponível e um aviso é exibido.
    public void configureAlgorithmAvailability(
            ComboBox<String> graphComboBox,
            ComboBox<String> algorithmComboBox,
            Label algorithmNotice
    ) {

        Runnable update = () -> {

            Graph graph = createGraph(graphComboBox.getValue());

            int cities = graph == null ? 0 : graph.getNodes().size();

            boolean bruteForceViable =
                    cities <= BruteForceService.PERMUTATION_LIMIT;

            List<String> options = bruteForceViable
                    ? List.of(DIJKSTRA, BRUTE_FORCE)
                    : List.of(DIJKSTRA);

            String previous = algorithmComboBox.getValue();

            algorithmComboBox.getItems().setAll(options);

            algorithmComboBox.setValue(
                    options.contains(previous) ? previous : DIJKSTRA
            );

            algorithmNotice.setText(
                    "Força Bruta indisponível com " + cities
                            + " cidades: seriam " + (cities - 1) + "! = "
                            + factorialText(cities - 1)
                            + " permutações. Use o Dijkstra."
            );

            algorithmNotice.setVisible(!bruteForceViable);
            algorithmNotice.setManaged(!bruteForceViable);
        };

        graphComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> update.run()
        );

        update.run();
    }

    // Escreve n! em notação científica, ex.: 3,6 × 10^14
    private String factorialText(int n) {

        double factorial = 1;

        for (int i = 2; i <= n; i++) {
            factorial *= i;
        }

        int exponent = (int) Math.floor(Math.log10(factorial));
        double mantissa = factorial / Math.pow(10, exponent);

        return String.format("%.1f", mantissa).replace('.', ',')
                + " × 10^" + exponent;
    }

    // ==================================================
    // EXECUÇÃO DOS ALGORITMOS
    // ==================================================

    public void configureSimulationExecution(
            Button runButton,
            ComboBox<String> algorithmComboBox,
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
            graphView.stopTruckAnimation();
            graphView.highlightShortestPath(null);

            String selectedAlgorithm = algorithmComboBox.getValue();
            String originName = originComboBox.getValue();

            // Verifica se o algoritmo foi selecionado
            if (selectedAlgorithm == null) {

                simulationStatus.setText(
                        "Status: selecione um algoritmo."
                );

                return;
            }

            // Verifica se o grafo foi selecionado
            Graph graph = createGraph(graphComboBox.getValue());

            if (graph == null) {

                simulationStatus.setText(
                        "Status: selecione um grafo válido."
                );

                return;
            }

            // Verifica se a cidade inicial foi selecionada
            if (originName == null) {

                simulationStatus.setText(
                        "Status: selecione a cidade de origem."
                );

                return;
            }

            Node origin = findNode(graph, originName);

            // Executa o algoritmo selecionado
            switch (selectedAlgorithm) {

                case DIJKSTRA -> executeDijkstra(
                        graph,
                        origin,
                        destinationComboBox.getValue(),
                        distanceValue,
                        citiesValue,
                        pathValue,
                        simulationStatus,
                        graphView
                );

                case BRUTE_FORCE -> executeBruteForce(
                        graph,
                        origin,
                        distanceValue,
                        citiesValue,
                        pathValue,
                        simulationStatus,
                        graphView
                );

                default -> simulationStatus.setText(
                        "Status: algoritmo não reconhecido."
                );
            }
        });
    }

    // ==================================================
    // EXECUÇÃO DO DIJKSTRA
    // ==================================================

    private void executeDijkstra(
            Graph graph,
            Node origin,
            String destinationName,
            Label distanceValue,
            Label citiesValue,
            Label pathValue,
            Label simulationStatus,
            GraphView graphView
    ) {

        if (destinationName == null) {

            simulationStatus.setText(
                    "Status: selecione a cidade de destino."
            );

            return;
        }

        Node destination = findNode(graph, destinationName);

        DijkstraResult result = dijkstraService.findShortestPath(
                graph,
                origin,
                destination
        );

        if (!result.hasPath()) {

            distanceValue.setText("-- km");
            citiesValue.setText("0");

            pathValue.setText(
                    "Não existe caminho entre essas cidades."
            );

            simulationStatus.setText(
                    "Status: caminho não encontrado."
            );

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

        // Destaca o menor caminho no grafo
        graphView.highlightShortestPath(result);

        graphView.animateRoute(result.getPath());
    }

    // ==================================================
    // EXECUÇÃO DA FORÇA BRUTA - CAIXEIRO-VIAJANTE
    // ==================================================

    private void executeBruteForce(
            Graph graph,
            Node origin,
            Label distanceValue,
            Label citiesValue,
            Label pathValue,
            Label simulationStatus,
            GraphView graphView
    ) {

        // Proteção: a interface já desabilita a opção, mas garantimos aqui
        if (graph.getNodes().size() > BruteForceService.PERMUTATION_LIMIT) {

            simulationStatus.setText(
                    "Status: Força Bruta inviável para "
                            + graph.getNodes().size() + " cidades."
            );

            return;
        }

        long startTime = System.nanoTime();

        TspResult result = bruteForceService.findShortestTour(
                graph,
                origin
        );

        long elapsedNanos = System.nanoTime() - startTime;

String elapsedText = elapsedNanos < 1_000_000
        ? (elapsedNanos / 1_000) + " µs"
        : (elapsedNanos / 1_000_000) + " ms";

        if (!result.hasTour()) {

            distanceValue.setText("-- km");
            citiesValue.setText("0");

            pathValue.setText(
                    "Não existe circuito que visite todas as cidades."
            );

            simulationStatus.setText(
                    "Status: circuito não encontrado."
            );

            return;
        }

        String path = result.getPath().stream()
                .map(Node::getName)
                .collect(Collectors.joining(" → "));

        distanceValue.setText(
                formatDistance(result.getDistance()) + " km"
        );

        // O último elemento é a cidade inicial repetida,
        // pois o circuito precisa retornar à origem.
        citiesValue.setText(
                String.valueOf(result.getPath().size() - 1)
        );

        pathValue.setText(path);

        simulationStatus.setText(
                "Status: " + result.getEvaluatedPermutations()
                        + " permutações testadas, "
                        + result.getValidTours()
                        + " circuitos válidos, em "
                        + elapsedText + "."
        );

        graphView.highlightTour(result.getPath());
        graphView.animateRoute(result.getPath());
    }

    // ==================================================
    // LIMPAR SIMULAÇÃO
    // ==================================================

    public void configureClearButton(
            Button clearButton,
            Label distanceValue,
            Label citiesValue,
            Label pathValue,
            Label simulationStatus,
            GraphView graphView
    ) {

        clearButton.setOnAction(event -> {
            graphView.stopTruckAnimation();

            distanceValue.setText("-- km");
            citiesValue.setText("--");

            pathValue.setText("Aguardando execução");

            simulationStatus.setText(
                    "Status: aguardando execução"
            );

            // Remove os destaques do grafo
            graphView.highlightShortestPath(null);
        });
    }

    // ==================================================
    // MÉTODOS AUXILIARES
    // ==================================================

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
                        new IllegalArgumentException(
                                "Cidade não encontrada: " + cityName
                        )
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
