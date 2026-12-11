package ru.sfedu.dndcampaign.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Recipe {
    private UUID id;
    private String name;
    private int requiredLevel;
    private int craftingTime;
    private Item resultItem;
    private List<RecipeIngredient> ingredients;

    public Recipe() {
        this.id = UUID.randomUUID();
        this.ingredients = new ArrayList<>();
    }

    public Recipe(UUID id, String name, int requiredLevel, int craftingTime,
                  Item resultItem, List<RecipeIngredient> ingredients) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.requiredLevel = requiredLevel;
        this.craftingTime = craftingTime;
        this.resultItem = resultItem;
        this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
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

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(int requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public int getCraftingTime() {
        return craftingTime;
    }

    public void setCraftingTime(int craftingTime) {
        this.craftingTime = craftingTime;
    }

    public Item getResultItem() {
        return resultItem;
    }

    public void setResultItem(Item resultItem) {
        this.resultItem = resultItem;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<RecipeIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recipe recipe)) return false;
        return Objects.equals(id, recipe.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}