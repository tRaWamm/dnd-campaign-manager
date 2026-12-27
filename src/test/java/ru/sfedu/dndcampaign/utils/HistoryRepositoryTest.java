package ru.sfedu.dndcampaign.utils;

import org.bson.Document;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.dndcampaign.Constants;
import ru.sfedu.dndcampaign.model.HistoryContent;
import ru.sfedu.dndcampaign.model.HistoryStatus;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HistoryRepositoryTest {

    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "dnd_campaign_history_test";
    private static final String COLLECTION_NAME = "history_content";

    private HistoryRepository repository;
    private List<UUID> createdIds;

    @Before
    public void setUp() {
        createdIds = new ArrayList<>();
        repository = new HistoryRepository(MONGO_URI, DB_NAME, COLLECTION_NAME);
    }

    @After
    public void tearDown() {
        if (repository != null) {
            try {
                repository.deleteByIds(createdIds);
            } catch (Exception ex) {
                // В тестах не роняем teardown поверх основной ошибки, если Mongo уже недоступна
            } finally {
                repository.close();
            }
        }
    }

    @Test
    public void testSaveAndFindHistoryPositive() {
        Quest quest = new Quest(
                UUID.randomUUID(),
                "Древний склеп",
                "Найти реликвию в склепе",
                "Реликвия предков",
                QuestStatus.ACTIVE,
                500,
                3,
                "Main"
        );

        HistoryContent saved = repository.saveHistory(
                quest,
                "createQuest",
                "dungeon_master",
                HistoryStatus.SUCCESS
        );
        createdIds.add(saved.getId());

        Assert.assertNotNull(saved.getId());
        Assert.assertEquals("Quest", saved.getClassName());
        Assert.assertEquals("dungeon_master", saved.getActor());
        Assert.assertEquals(HistoryStatus.SUCCESS, saved.getStatus());

        Optional<Document> found = repository.findById(saved.getId());
        Assert.assertTrue(found.isPresent());
        Assert.assertEquals("Quest", found.get().getString("className"));
        Assert.assertEquals("createQuest", found.get().getString("methodName"));

        List<Document> successQuests = repository.findByClassNameAndStatus("Quest", HistoryStatus.SUCCESS);
        Assert.assertTrue(successQuests.stream().anyMatch(d -> saved.getId().toString().equals(d.getString("_id"))));

        List<Document> allQuests = repository.findByClassNameAndStatus("Quest", null);
        Assert.assertTrue(allQuests.stream().anyMatch(d -> saved.getId().toString().equals(d.getString("_id"))));
    }

    @Test
    public void testDefaultActorAndFindByNullIdNegative() {
        Quest quest = new Quest();
        quest.setTitle("Тестовый квест");

        HistoryContent saved = repository.saveHistory(quest, "updateQuest", null, HistoryStatus.FAULT);
        createdIds.add(saved.getId());

        Assert.assertEquals(Constants.DEFAULT_ACTOR, saved.getActor());

        Optional<Document> nullResult = repository.findById(null);
        Assert.assertFalse(nullResult.isPresent());

        Optional<Document> missingResult = repository.findById(UUID.randomUUID());
        Assert.assertFalse(missingResult.isPresent());
    }
}