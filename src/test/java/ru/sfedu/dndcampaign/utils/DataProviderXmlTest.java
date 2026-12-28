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

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DataProviderXmlTest extends TestBase {

    private static final String TEST_XML = "target/test-data/nodes-test.xml";
    private DataProviderXml provider;

    @Before
    public void setUp() throws Exception {
        Files.deleteIfExists(Paths.get(TEST_XML));
        provider = new DataProviderXml(TEST_XML);
        provider.initDataSource();
    }

    @After
    public void tearDown() throws Exception {
        Files.deleteIfExists(Paths.get(TEST_XML));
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
    public void testGetAllRecordsPositive() throws Exception {
        Npc npc = createNpc();
        Location loc = createLocation();
        provider.saveRecord(npc);
        provider.saveRecord(loc);

        List<Node> all = provider.getAllRecords();
        Assert.assertEquals(2, all.size());
    }

    @Test
    public void testDeleteRecordPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);
        Assert.assertTrue(provider.deleteRecord(npc.getId()));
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

    @Test(expected = IllegalArgumentException.class)
    public void testSaveNullNodeNegative() throws Exception {
        provider.saveRecord(null);
    }

    @Test
    public void testSaveOverwritesSameIdPositive() throws Exception {
        Npc npc = createNpc();
        provider.saveRecord(npc);
        npc.setName("Изменённое имя");
        provider.saveRecord(npc);

        List<Node> all = provider.getAllRecords();
        Assert.assertEquals(1, all.size());
        Assert.assertEquals("Изменённое имя", all.get(0).getName());
    }
}