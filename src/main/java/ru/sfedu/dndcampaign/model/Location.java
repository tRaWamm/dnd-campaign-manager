package ru.sfedu.dndcampaign.model;

import java.util.UUID;

public class Location extends Node {
    private int x;
    private int y;

    public Location() {
        super();
    }

    public Location(UUID id, String name, String description, int x, int y) {
        super(id, name, description);
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }
}