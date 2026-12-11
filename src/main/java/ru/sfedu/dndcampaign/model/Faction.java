package ru.sfedu.dndcampaign.model;

import java.util.UUID;

public class Faction extends Node {
    private String type;
    private int influence;

    public Faction() {
        super();
    }

    public Faction(UUID id, String name, String description, String type, int influence) {
        super(id, name, description);
        this.type = type;
        this.influence = influence;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getInfluence() {
        return influence;
    }

    public void setInfluence(int influence) {
        this.influence = influence;
    }
}