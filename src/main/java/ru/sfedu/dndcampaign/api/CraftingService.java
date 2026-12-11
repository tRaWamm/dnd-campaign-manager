package ru.sfedu.dndcampaign.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.model.*;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class CraftingService {
    private static final Logger log = LogManager.getLogger(CraftingService.class);

    public boolean canCraft(PlayerCharacter character, Inventory inventory, Recipe recipe) {
        log.debug("canCraft[0]: characterLevel={}, recipeReqLevel={}",
                character != null ? character.getLevel() : -1,
                recipe != null ? recipe.getRequiredLevel() : -1);
        if (character == null || inventory == null || recipe == null) {
            return false;
        }
        if (character.getLevel() < recipe.getRequiredLevel()) {
            log.warn("Character level {} is lower than recipe required level {}",
                    character.getLevel(), recipe.getRequiredLevel());
            return false;
        }

        Map<UUID, Integer> availableByItemId = inventory.getItems().stream()
                .collect(Collectors.toMap(InventoryItem::getItemId, InventoryItem::getQuantity, Integer::sum));

        boolean enoughIngredients = recipe.getIngredients().stream()
                .allMatch(ing -> availableByItemId.getOrDefault(ing.getItemId(), 0) >= ing.getQuantity());

        log.debug("canCraft[1]: enoughIngredients={}", enoughIngredients);
        return enoughIngredients;
    }

    public boolean craftItem(PlayerCharacter character, Inventory inventory, Recipe recipe) {
        log.debug("craftItem[0]: starting craft for recipe={}", recipe != null ? recipe.getName() : "null");
        if (!canCraft(character, inventory, recipe)) {
            log.info("Craft conditions not met for recipe={}", recipe != null ? recipe.getName() : "null");
            return false;
        }

        // Списание ингредиентов
        recipe.getIngredients().forEach(ing -> {
            inventory.getItems().stream()
                    .filter(invItem -> invItem.getItemId().equals(ing.getItemId()))
                    .findFirst()
                    .ifPresent(invItem -> {
                        int updatedQty = invItem.getQuantity() - ing.getQuantity();
                        invItem.setQuantity(updatedQty);
                        log.debug("Decremented item {} quantity to {}", ing.getItemId(), updatedQty);
                    });
        });

        inventory.getItems().removeIf(invItem -> invItem.getQuantity() <= 0);

        // Добавление результата крафта
        Item result = recipe.getResultItem();
        if (result != null) {
            inventory.getItems().stream()
                    .filter(invItem -> invItem.getItemId().equals(result.getId()))
                    .findFirst()
                    .ifPresentOrElse(
                            invItem -> invItem.setQuantity(invItem.getQuantity() + 1),
                            () -> inventory.getItems().add(
                                    new InventoryItem(inventory.getId(), result.getId(), 1, result)
                            )
                    );
            log.info("Crafted item '{}' into inventory {}", result.getName(), inventory.getId());
        }

        return true;
    }
}