package ru.sfedu.dndcampaign.model;

import java.util.UUID;

public class Npc extends Node {
    private NpcStatus status;
    private String race;
    private String alignment;
    private int level;
    private String className;

    public Npc() {
        super();
    }

    public Npc(UUID id, String name, String description, NpcStatus status,
               String race, String alignment, int level, String className) {
        super(id, name, description);
        this.status = status;
        this.race = race;
        this.alignment = alignment;
        this.level = level;
        this.className = className;
    }

    public NpcStatus getStatus() {
        return status;
    }

    public void setStatus(NpcStatus status) {
        this.status = status;
    }

    public String getRace() {
        return race;
    }

    public void setRace(String race) {
        this.race = race;
    }

    public String getAlignment() {
        return alignment;
    }

    public void setAlignment(String alignment) {
        this.alignment = alignment;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}