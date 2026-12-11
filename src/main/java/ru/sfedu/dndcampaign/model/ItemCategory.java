package ru.sfedu.dndcampaign.model;

import java.util.Objects;
import java.util.UUID;

public class ItemCategory {
    private UUID id;
    private String name;

    public ItemCategory() {
        this.id = UUID.randomUUID();
    }

    public ItemCategory(UUID id, String name) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemCategory that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}