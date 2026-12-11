package ru.sfedu.dndcampaign.model;

import java.util.Objects;
import java.util.UUID;

public class InventoryItem {
    private UUID inventoryId;
    private UUID itemId;
    private int quantity;
    private Item item;

    public InventoryItem() {
    }

    public InventoryItem(UUID inventoryId, UUID itemId, int quantity, Item item) {
        this.inventoryId = inventoryId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.item = item;
    }

    public UUID getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(UUID inventoryId) {
        this.inventoryId = inventoryId;
    }

    public UUID getItemId() {
        return itemId;
    }

    public void setItemId(UUID itemId) {
        this.itemId = itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InventoryItem that)) return false;
        return Objects.equals(inventoryId, that.inventoryId) && Objects.equals(itemId, that.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inventoryId, itemId);
    }
}