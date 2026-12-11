package ru.sfedu.dndcampaign.utils;

import org.junit.Assert;
import org.junit.Test;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JsonHistoryConverterTest {

    @Test
    public void testConvertObjectAndBackPositive() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        Npc npc = new Npc(
                UUID.randomUUID(),
                "Эльдар",
                "Хранитель архива",
                NpcStatus.ALIVE,
                "Elf",
                "Lawful Good",
                5,
                "Wizard"
        );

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

    @Test(expected = IllegalArgumentException.class)
    public void testObjectToMapNullNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.objectToMap(null);
    }

    @Test(expected = ClassCastException.class)
    public void testJsonArrayToObjectListInvalidTypeNegative() {
        JsonHistoryConverter converter = new JsonHistoryConverter();
        converter.jsonArrayToObjectList(List.of(Map.of("level", "not_an_int")), Npc.class);
    }
}