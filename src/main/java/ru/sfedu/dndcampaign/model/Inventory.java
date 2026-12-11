package ru.sfedu.dndcampaign.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Inventory {
    private UUID id;
    private UUID ownerId;
    private List<InventoryItem> items;

    public Inventory() {
        this.id = UUID.randomUUID();
        this.items = new ArrayList<>();
    }

    public Inventory(UUID id, UUID ownerId, List<InventoryItem> items) {
        this.id = id != null ? id : UUID.randomUUID();
        this.ownerId = ownerId;
        this.items = items != null ? items : new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public List<InventoryItem> getItems() {
        return items;
    }

    public void setItems(List<InventoryItem> items) {
        this.items = items;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Inventory inventory)) return false;
        return Objects.equals(id, inventory.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}