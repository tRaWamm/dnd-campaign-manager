package ru.sfedu.dndcampaign;

import ru.sfedu.dndcampaign.model.Campaign;
import ru.sfedu.dndcampaign.model.Edge;
import ru.sfedu.dndcampaign.model.Faction;
import ru.sfedu.dndcampaign.model.Graph;
import ru.sfedu.dndcampaign.model.Inventory;
import ru.sfedu.dndcampaign.model.InventoryItem;
import ru.sfedu.dndcampaign.model.Item;
import ru.sfedu.dndcampaign.model.ItemCategory;
import ru.sfedu.dndcampaign.model.ItemSource;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.NodeRecord;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;
import ru.sfedu.dndcampaign.model.PlayerCharacter;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;
import ru.sfedu.dndcampaign.model.Recipe;
import ru.sfedu.dndcampaign.model.RecipeIngredient;
import ru.sfedu.dndcampaign.model.RelationType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TestBase {

    public Quest createQuest() {
        return new Quest(
                UUID.randomUUID(),
                "Древний склеп",
                "Найти реликвию в склепе",
                "Реликвия предков",
                QuestStatus.ACTIVE,
                500,
                3,
                "Main"
        );
    }

    public Npc createNpc() {
        return new Npc(
                UUID.randomUUID(),
                "Эльдар",
                "Хранитель архива",
                NpcStatus.ALIVE,
                "Elf",
                "Lawful Good",
                5,
                "Wizard"
        );
    }

    public Location createLocation() {
        return new Location(
                UUID.randomUUID(),
                "Таверна",
                "Место встречи",
                10,
                20
        );
    }

    public Faction createFaction() {
        return new Faction(
                UUID.randomUUID(),
                "Орден Света",
                "Защитники королевства",
                "Religious",
                75
        );
    }

    public PlayerCharacter createPlayerCharacter() {
        return new PlayerCharacter(
                UUID.randomUUID(),
                "Арагорн",
                "Следопыт Севера",
                10,
                "Ranger",
                85,
                16,
                14,
                12,
                13,
                15
        );
    }

    public ItemCategory createItemCategory() {
        return new ItemCategory(UUID.randomUUID(), "Weapon");
    }

    public Item createItem() {
        return new Item(
                UUID.randomUUID(),
                "Меч рассвета",
                "Магический меч",
                2.5,
                "Rare",
                ItemSource.CUSTOM,
                createItemCategory()
        );
    }

    public Recipe createRecipe() {
        Item result = createItem();
        RecipeIngredient ingredient = new RecipeIngredient(
                UUID.randomUUID(),
                createItem().getId(),
                2,
                createItem()
        );
        return new Recipe(
                UUID.randomUUID(),
                "Рецепт меча рассвета",
                5,
                60,
                result,
                new ArrayList<>(List.of(ingredient))
        );
    }

    public Inventory createInventory() {
        InventoryItem item = new InventoryItem(
                UUID.randomUUID(),
                createItem().getId(),
                3,
                createItem()
        );
        return new Inventory(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new ArrayList<>(List.of(item))
        );
    }

    public Edge createEdge() {
        return new Edge(
                UUID.randomUUID(),
                RelationType.ALLY,
                createNpc(),
                createNpc()
        );
    }

    public Graph createGraph() {
        return new Graph(
                UUID.randomUUID(),
                "Граф кампании",
                new ArrayList<>(List.of(createNpc(), createLocation())),
                new ArrayList<>(List.of(createEdge()))
        );
    }

    public Campaign createCampaign() {
        return new Campaign(
                UUID.randomUUID(),
                "Кампания Теней",
                "Эпическое приключение",
                createGraph(),
                new ArrayList<>(List.of(createPlayerCharacter()))
        );
    }

    public Node createNode() {
        return createNpc();
    }

    public NodeRecord createNodeRecord() {
        return new NodeRecord();
    }
}