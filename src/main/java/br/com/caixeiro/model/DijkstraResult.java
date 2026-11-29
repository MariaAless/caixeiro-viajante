
package br.com.caixeiro.model;

import java.util.List;

public class DijkstraResult {

    private final List<Node> path;
    private final double distance;

    public DijkstraResult(List<Node> path, double distance) {
        this.path = List.copyOf(path);
        this.distance = distance;
    }

    public List<Node> getPath() {
        return path;
    }

    public double getDistance() {
        return distance;
    }

    public boolean hasPath() {
        return !path.isEmpty();
    }
}
