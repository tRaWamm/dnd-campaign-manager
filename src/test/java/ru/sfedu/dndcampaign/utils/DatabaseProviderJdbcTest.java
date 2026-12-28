package ru.sfedu.dndcampaign.utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.dndcampaign.TestBase;
import ru.sfedu.dndcampaign.model.Faction;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.Quest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DatabaseProviderJdbcTest extends TestBase {

    private static final String TEST_URL = "jdbc:h2:mem:dnd_test;DB_CLOSE_DELAY=-1";
    private static final String TEST_USER = "sa";
    private static final String TEST_PASSWORD = "";
    private static final String TEST_DRIVER = "org.h2.Driver";

    private DatabaseProviderJdbc provider;

    @Before
    public void setUp() throws Exception {
        provider = new DatabaseProviderJdbc(TEST_URL, TEST_USER, TEST_PASSWORD, TEST_DRIVER);
        provider.initDataSource();
        // чистим таблицу перед каждым тестом
        for (Node n : provider.getAllRecords()) {
            provider.deleteRecord(n.getId());
        }
    }

    @After
    public void tearDown() throws Exception {
        if (provider != null) {
            provider.close();
        }
    }

    @Test
    public void testSaveAndGetNpcPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);

        Optional<Node> found = provider.getRecordById(npc.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertTrue(found.get() instanceof Npc);
        Npc restored = (Npc) found.get();
        Assert.assertEquals(npc.getName(), restored.getName());
        Assert.assertEquals(npc.getStatus(), restored.getStatus());
        Assert.assertEquals(npc.getRace(), restored.getRace());
        Assert.assertEquals(npc.getLevel(), restored.getLevel());
    }

    @Test
    public void testSaveAndGetLocationPositive() throws Exception {
        Location loc = createLocation();
        provider.saveRecord(loc);

        Optional<Node> found = provider.getRecordById(loc.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertTrue(found.get() instanceof Location);
        Location restored = (Location) found.get();
        Assert.assertEquals(loc.getX(), restored.getX());
        Assert.assertEquals(loc.getY(), restored.getY());
    }

    @Test
    public void testSaveAndGetQuestPositive() throws Exception {
        Quest quest = createQuest();
        provider.saveRecord(quest);

        Optional<Node> found = provider.getRecordById(quest.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertTrue(found.get() instanceof Quest);
        Quest restored = (Quest) found.get();
        Assert.assertEquals(quest.getTitle(), restored.getTitle());
        Assert.assertEquals(quest.getExperienceReward(), restored.getExperienceReward());
    }

    @Test
    public void testSaveAndGetFactionPositive() throws Exception {
        Faction faction = createFaction();
        provider.saveRecord(faction);

        Optional<Node> found = provider.getRecordById(faction.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertTrue(found.get() instanceof Faction);
        Faction restored = (Faction) found.get();
        Assert.assertEquals(faction.getType(), restored.getType());
        Assert.assertEquals(faction.getInfluence(), restored.getInfluence());
    }

    @Test
    public void testUpdateRecordPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);

        npc.setName("Изменённое имя");
        npc.setLevel(10);
        boolean updated = provider.updateRecord(npc);
        Assert.assertTrue(updated);

        Optional<Node> found = provider.getRecordById(npc.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertEquals("Изменённое имя", found.get().getName());
        Assert.assertEquals(10, ((Npc) found.get()).getLevel());
    }

    @Test
    public void testUpdateNonExistentNegative() throws Exception {
        Npc npc = createNpc();
        boolean updated = provider.updateRecord(npc);
        Assert.assertFalse(updated);
    }

    @Test
    public void testGetAllRecordsPositive() throws Exception {
        provider.saveRecord(createNpc());
        provider.saveRecord(createLocation());
        provider.saveRecord(createQuest());

        List<Node> all = provider.getAllRecords();
        Assert.assertEquals(3, all.size());
    }

    @Test
    public void testDeleteRecordPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);
        Assert.assertTrue(provider.getRecordById(npc.getId()).isPresent());

        boolean deleted = provider.deleteRecord(npc.getId());
        Assert.assertTrue(deleted);
        Assert.assertFalse(provider.getRecordById(npc.getId()).isPresent());
    }

    @Test
    public void testDeleteNonExistentNegative() throws Exception {
        Assert.assertFalse(provider.deleteRecord(UUID.randomUUID()));
    }

    @Test
    public void testGetByNullIdNegative() throws Exception {
        Assert.assertFalse(provider.getRecordById(null).isPresent());
    }

    @Test
    public void testDeleteNullIdNegative() throws Exception {
        Assert.assertFalse(provider.deleteRecord(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveNullNodeNegative() throws Exception {
        provider.saveRecord(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateNullNodeNegative() throws Exception {
        provider.updateRecord(null);
    }

    @Test
    public void testSaveOverwritesSameIdPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);
        npc.setName("Перезаписано");
        provider.saveRecord(npc);

        List<Node> all = provider.getAllRecords();
        Assert.assertEquals(1, all.size());
        Assert.assertEquals("Перезаписано", all.get(0).getName());
    }
}