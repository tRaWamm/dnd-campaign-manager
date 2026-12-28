package ru.sfedu.dndcampaign.utils;

import org.junit.Assert;
import org.junit.Test;
import ru.sfedu.dndcampaign.TestBase;
import ru.sfedu.dndcampaign.model.Faction;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.NodeRecord;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.Quest;

import java.util.UUID;

public class NodeRecordMapperTest extends TestBase {

    private final NodeRecordMapper mapper = new NodeRecordMapper();

    @Test
    public void testToRecordNpcPositive() {
        Npc npc = createNpc();
        NodeRecord r = mapper.toRecord(npc);
        Assert.assertEquals(npc.getId().toString(), r.getId());
        Assert.assertEquals("npc", r.getType());
        Assert.assertEquals(npc.getName(), r.getName());
        Assert.assertEquals(npc.getStatus().name(), r.getNpcStatus());
        Assert.assertEquals(npc.getRace(), r.getRace());
        Assert.assertEquals(npc.getLevel(), r.getLevel());
    }

    @Test
    public void testToRecordLocationPositive() {
        Location loc = createLocation();
        NodeRecord r = mapper.toRecord(loc);
        Assert.assertEquals("location", r.getType());
        Assert.assertEquals(loc.getX(), r.getX());
        Assert.assertEquals(loc.getY(), r.getY());
    }

    @Test
    public void testToRecordQuestPositive() {
        Quest q = createQuest();
        NodeRecord r = mapper.toRecord(q);
        Assert.assertEquals("quest", r.getType());
        Assert.assertEquals(q.getTitle(), r.getTitle());
        Assert.assertEquals(q.getExperienceReward(), r.getExperienceReward());
    }

    @Test
    public void testToRecordFactionPositive() {
        Faction f = createFaction();
        NodeRecord r = mapper.toRecord(f);
        Assert.assertEquals("faction", r.getType());
        Assert.assertEquals(f.getType(), r.getFactionType());
        Assert.assertEquals(f.getInfluence(), r.getInfluence());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToRecordNullNegative() {
        mapper.toRecord(null);
    }

    @Test
    public void testFromRecordNpcPositive() {
        Npc npc = createNpc();
        NodeRecord r = mapper.toRecord(npc);
        Node restored = mapper.fromRecord(r);
        Assert.assertTrue(restored instanceof Npc);
        Assert.assertEquals(npc.getName(), restored.getName());
        Assert.assertEquals(npc.getId(), restored.getId());
    }

    @Test
    public void testFromRecordLocationPositive() {
        Location loc = createLocation();
        NodeRecord r = mapper.toRecord(loc);
        Node restored = mapper.fromRecord(r);
        Assert.assertTrue(restored instanceof Location);
        Assert.assertEquals(loc.getX(), ((Location) restored).getX());
    }

    @Test
    public void testFromRecordQuestPositive() {
        Quest q = createQuest();
        NodeRecord r = mapper.toRecord(q);
        Node restored = mapper.fromRecord(r);
        Assert.assertTrue(restored instanceof Quest);
        Assert.assertEquals(q.getTitle(), ((Quest) restored).getTitle());
    }

    @Test
    public void testFromRecordFactionPositive() {
        Faction f = createFaction();
        NodeRecord r = mapper.toRecord(f);
        Node restored = mapper.fromRecord(r);
        Assert.assertTrue(restored instanceof Faction);
        Assert.assertEquals(f.getType(), ((Faction) restored).getType());
    }

    @Test
    public void testFromRecordNullIdGeneratesNewUuidPositive() {
        NodeRecord r = new NodeRecord();
        r.setType("location");
        r.setName("Без id");
        Node restored = mapper.fromRecord(r);
        Assert.assertNotNull(restored.getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromRecordNullNegative() {
        mapper.fromRecord(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromRecordUnknownTypeNegative() {
        NodeRecord r = new NodeRecord();
        r.setId(UUID.randomUUID().toString());
        r.setType("unknown_type");
        mapper.fromRecord(r);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromRecordInvalidUuidNegative() {
        NodeRecord r = new NodeRecord();
        r.setId("not-a-uuid");
        r.setType("npc");
        mapper.fromRecord(r);
    }
}