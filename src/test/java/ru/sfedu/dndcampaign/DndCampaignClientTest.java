package ru.sfedu.dndcampaign;

import org.junit.Assert;
import org.junit.Test;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;

import java.io.File;
import java.util.List;
import java.util.UUID;

public class DndCampaignClientTest extends TestBase {

    @Test
    public void testLogBasicSystemInfo() {
        DndCampaignClient client = new DndCampaignClient();
        client.logBasicSystemInfo();

        File logFile = new File("logs/dnd-campaign.log");
        System.out.println("Log file location: " + logFile.getAbsolutePath());
        Assert.assertTrue("Файл лога должен существовать", logFile.exists());
        Assert.assertTrue("Файл лога не должен быть пустым", logFile.length() > 0);
    }

    @Test
    public void testFilterNodesByRegexPositive() {
        DndCampaignClient client = new DndCampaignClient();
        Npc npc1 = new Npc(UUID.randomUUID(), "NPC_Garrick", "Guard",
                NpcStatus.ALIVE, "Human", "Neutral", 2, "Fighter");
        Npc npc2 = new Npc(UUID.randomUUID(), "NPC_Vex", "Rogue",
                NpcStatus.ALIVE, "Elf", "Chaotic Good", 3, "Rogue");
        Location loc = new Location(UUID.randomUUID(), "LOC_Tavern", "Inn", 10, 20);

        List<Node> allNodes = List.of(npc1, npc2, loc);
        List<Node> npcs = client.filterNodesByRegex(allNodes, "^NPC_.*");

        Assert.assertEquals(2, npcs.size());
        Assert.assertEquals("NPC_Garrick", npcs.get(0).getName());
        Assert.assertEquals("NPC_Vex", npcs.get(1).getName());
    }

    @Test
    public void testFilterNodesByRegexNegative() {
        DndCampaignClient client = new DndCampaignClient();
        List<Node> resultWhenNull = client.filterNodesByRegex(null, "^NPC_.*");
        Assert.assertTrue(resultWhenNull.isEmpty());

        Location loc = new Location(UUID.randomUUID(), "Tavern", "Inn", 1, 1);
        List<Node> resultWhenBlankRegex = client.filterNodesByRegex(List.of(loc), "   ");
        Assert.assertTrue(resultWhenBlankRegex.isEmpty());
    }
}