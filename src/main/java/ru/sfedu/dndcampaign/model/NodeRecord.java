package ru.sfedu.dndcampaign.model;

import java.util.UUID;

public class NodeRecord {
    private String id;
    private String type;
    private String name;
    private String description;
    // Npc
    private String npcStatus;
    private String race;
    private String alignment;
    private int level;
    private String className;
    // Location
    private int x;
    private int y;
    // Quest
    private String title;
    private String questStatus;
    private int experienceReward;
    private int requiredLevel;
    private String questType;
    // Faction
    private String factionType;
    private int influence;

    public NodeRecord() {
    }

    // геттеры/сеттеры для всех полей
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getNpcStatus() { return npcStatus; }
    public void setNpcStatus(String npcStatus) { this.npcStatus = npcStatus; }
    public String getRace() { return race; }
    public void setRace(String race) { this.race = race; }
    public String getAlignment() { return alignment; }
    public void setAlignment(String alignment) { this.alignment = alignment; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getQuestStatus() { return questStatus; }
    public void setQuestStatus(String questStatus) { this.questStatus = questStatus; }
    public int getExperienceReward() { return experienceReward; }
    public void setExperienceReward(int experienceReward) { this.experienceReward = experienceReward; }
    public int getRequiredLevel() { return requiredLevel; }
    public void setRequiredLevel(int requiredLevel) { this.requiredLevel = requiredLevel; }
    public String getQuestType() { return questType; }
    public void setQuestType(String questType) { this.questType = questType; }
    public String getFactionType() { return factionType; }
    public void setFactionType(String factionType) { this.factionType = factionType; }
    public int getInfluence() { return influence; }
    public void setInfluence(int influence) { this.influence = influence; }

    public UUID uuid() {
        return id == null ? null : UUID.fromString(id);
    }
}