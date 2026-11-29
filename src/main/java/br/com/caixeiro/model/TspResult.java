
package br.com.caixeiro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TspResult {

    private final List<Node> path;
    private final double distance;

    public TspResult(List<Node> path, double distance) {
        this.path = new ArrayList<>(path);
        this.distance = distance;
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
}
