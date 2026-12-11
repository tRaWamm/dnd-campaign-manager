package ru.sfedu.dndcampaign.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Graph {
    private UUID id;
    private String name;
    private List<Node> nodes;
    private List<Edge> edges;

    public Graph() {
        this.id = UUID.randomUUID();
        this.nodes = new ArrayList<>();
        this.edges = new ArrayList<>();
    }

    public Graph(UUID id, String name, List<Node> nodes, List<Edge> edges) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.nodes = nodes != null ? nodes : new ArrayList<>();
        this.edges = edges != null ? edges : new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public void setNodes(List<Node> nodes) {
        this.nodes = nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public void setEdges(List<Edge> edges) {
        this.edges = edges;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Graph graph)) return false;
        return Objects.equals(id, graph.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}