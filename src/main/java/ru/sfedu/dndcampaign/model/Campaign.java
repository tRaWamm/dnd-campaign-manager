package ru.sfedu.dndcampaign.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Campaign {
    private UUID id;
    private String name;
    private String description;
    private Graph graph;
    private List<PlayerCharacter> playerCharacters;

    public Campaign() {
        this.id = UUID.randomUUID();
        this.graph = new Graph();
        this.playerCharacters = new ArrayList<>();
    }

    public Campaign(UUID id, String name, String description,
                    Graph graph, List<PlayerCharacter> playerCharacters) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.graph = graph != null ? graph : new Graph();
        this.playerCharacters = playerCharacters != null ? playerCharacters : new ArrayList<>();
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

    public Graph getGraph() {
        return graph;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }

    public List<PlayerCharacter> getPlayerCharacters() {
        return playerCharacters;
    }

    public void setPlayerCharacters(List<PlayerCharacter> playerCharacters) {
        this.playerCharacters = playerCharacters;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Campaign campaign)) return false;
        return Objects.equals(id, campaign.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}