package ru.sfedu.dndcampaign.model;

import java.util.Objects;
import java.util.UUID;

public class Edge {
    private UUID id;
    private RelationType relationType;
    private Node sourceNode;
    private Node targetNode;

    public Edge() {
        this.id = UUID.randomUUID();
    }

    public Edge(UUID id, RelationType relationType, Node sourceNode, Node targetNode) {
        this.id = id != null ? id : UUID.randomUUID();
        this.relationType = relationType;
        this.sourceNode = sourceNode;
        this.targetNode = targetNode;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public RelationType getRelationType() {
        return relationType;
    }

    public void setRelationType(RelationType relationType) {
        this.relationType = relationType;
    }

    public Node getSourceNode() {
        return sourceNode;
    }

    public void setSourceNode(Node sourceNode) {
        this.sourceNode = sourceNode;
    }

    public Node getTargetNode() {
        return targetNode;
    }

    public void setTargetNode(Node targetNode) {
        this.targetNode = targetNode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Edge edge)) return false;
        return Objects.equals(id, edge.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}