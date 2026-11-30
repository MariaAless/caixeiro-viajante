package br.com.caixeiro.model;

import java.util.Objects;

public class Node {
    private final String id;
    private final String name;

    public Node(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Dois nós são iguais se tiverem o mesmo id,
    // mesmo que venham de instâncias diferentes do grafo.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Node node)) {
            return false;
        }

        return Objects.equals(id, node.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}