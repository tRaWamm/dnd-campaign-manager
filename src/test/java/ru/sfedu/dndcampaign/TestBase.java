package ru.sfedu.dndcampaign;

import ru.sfedu.dndcampaign.model.Faction;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;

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
}