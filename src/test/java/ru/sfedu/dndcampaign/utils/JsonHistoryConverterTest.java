package ru.sfedu.dndcampaign.utils;

import org.junit.Assert;
import org.junit.Test;
import ru.sfedu.dndcampaign.TestBase;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JsonHistoryConverterTest extends TestBase {

    @Test
    public void testConvertObjectAndBackPositive() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        Npc npc = createNpc();

        Map<String, Object> map = converter.objectToMap(npc);
        String json = converter.objectToJson(npc);

        System.out.println("NPC as JSON: " + json);
        Assert.assertEquals("Эльдар", map.get("name"));
        Assert.assertTrue(json.contains("Эльдар"));

        List<Npc> restored = converter.jsonArrayToObjectList(List.of(map), Npc.class);
        Assert.assertEquals(1, restored.size());
        Assert.assertEquals("Эльдар", restored.get(0).getName());
        Assert.assertEquals(NpcStatus.ALIVE, restored.get(0).getStatus());
    }

    @Test
    public void testJsonToObjectPositive() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        Npc npc = createNpc();

        String json = converter.objectToJson(npc);
        Npc restored = converter.jsonToObject(json, Npc.class);

        Assert.assertNotNull(restored);
        Assert.assertEquals(npc.getId(), restored.getId());
        Assert.assertEquals(npc.getName(), restored.getName());
        Assert.assertEquals(npc.getStatus(), restored.getStatus());
    }

    @Test
    public void testObjectListToJsonPositive() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        Npc npc1 = createNpc();
        Npc npc2 = createNpc();

        String json = converter.objectListToJson(List.of(npc1, npc2));
        Assert.assertTrue(json.startsWith("["));
        Assert.assertTrue(json.contains("Эльдар"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testObjectToMapNullNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.objectToMap(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testObjectToJsonNullNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.objectToJson(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testJsonToObjectBlankNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonToObject("   ", Npc.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testJsonToObjectNullClassNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonToObject("{\"name\":\"x\"}", null);
    }

    @Test(expected = IllegalStateException.class)
    public void testJsonToObjectMalformedJsonNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonToObject("{not valid json", Npc.class);
    }

    @Test(expected = ClassCastException.class)
    public void testJsonArrayToObjectListInvalidTypeNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonArrayToObjectList(List.of(Map.of("level", "not_an_int")), Npc.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testJsonArrayToObjectListNullSourceNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonArrayToObjectList(null, Npc.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testObjectListToJsonNullNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.objectListToJson(null);
    }
}