package ru.sfedu.dndcampaign.model;

import java.util.UUID;

public class Quest extends Node {
    private String title;
    private QuestStatus status;
    private int experienceReward;
    private int requiredLevel;
    private String questType;

    public Quest() {
        super();
    }

    public Quest(UUID id, String name, String description, String title,
                 QuestStatus status, int experienceReward, int requiredLevel, String questType) {
        super(id, name, description);
        this.title = title;
        this.status = status;
        this.experienceReward = experienceReward;
        this.requiredLevel = requiredLevel;
        this.questType = questType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public QuestStatus getStatus() {
        return status;
    }

    public void setStatus(QuestStatus status) {
        this.status = status;
    }

    public int getExperienceReward() {
        return experienceReward;
    }

    public void setExperienceReward(int experienceReward) {
        this.experienceReward = experienceReward;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(int requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public String getQuestType() {
        return questType;
    }

    public void setQuestType(String questType) {
        this.questType = questType;
    }
}