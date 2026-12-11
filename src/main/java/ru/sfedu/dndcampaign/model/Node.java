package ru.sfedu.dndcampaign.model;

import java.util.Objects;
import java.util.UUID;

public abstract class Node {
    private UUID id;
    private String name;
    private String description;

    public Node() {
        this.id = UUID.randomUUID();
    }

    public Node(UUID id, String name, String description) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Node node)) return false;
        return Objects.equals(id, node.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}