package br.com.caixeiro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TspResult {

    private final List<Node> path;
    private final double distance;
    private final long evaluatedPermutations;
    private final long validTours;

    public TspResult(List<Node> path, double distance) {
        this(path, distance, 0, 0);
    }

    public TspResult(
            List<Node> path,
            double distance,
            long evaluatedPermutations,
            long validTours
    ) {
        this.path = new ArrayList<>(path);
        this.distance = distance;
        this.evaluatedPermutations = evaluatedPermutations;
        this.validTours = validTours;
    }

    public boolean hasTour() {
        return !path.isEmpty();
    }

    public List<Node> getPath() {
        return Collections.unmodifiableList(path);
    }

    public double getDistance() {
        return distance;
    }

    public long getEvaluatedPermutations() {
        return evaluatedPermutations;
    }

    public long getValidTours() {
        return validTours;
    }
}