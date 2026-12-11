package ru.sfedu.dndcampaign.model;

import java.util.Objects;
import java.util.UUID;

public class RecipeIngredient {
    private UUID recipeId;
    private UUID itemId;
    private int quantity;
    private Item item;

    public RecipeIngredient() {
    }

    public RecipeIngredient(UUID recipeId, UUID itemId, int quantity, Item item) {
        this.recipeId = recipeId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.item = item;
    }

    public UUID getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(UUID recipeId) {
        this.recipeId = recipeId;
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
        if (!(o instanceof RecipeIngredient that)) return false;
        return Objects.equals(recipeId, that.recipeId) && Objects.equals(itemId, that.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipeId, itemId);
    }
}