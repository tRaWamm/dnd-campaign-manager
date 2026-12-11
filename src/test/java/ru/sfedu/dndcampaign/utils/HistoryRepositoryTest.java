package ru.sfedu.dndcampaign.utils;

import org.bson.Document;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Test;
import ru.sfedu.dndcampaign.Constants;
import ru.sfedu.dndcampaign.model.HistoryContent;
import ru.sfedu.dndcampaign.model.HistoryStatus;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;

import java.net.Socket;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HistoryRepositoryTest {

    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "dnd_campaign_history_test";
    private static final String COLLECTION_NAME = "history_content";

    private boolean isMongoReachable() {
        try (Socket socket = new Socket("localhost", 27017)) {
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Test
    public void testSaveAndFindHistoryPositive() {
        Assume.assumeTrue("MongoDB is not running on localhost:27017, skipping DB test", isMongoReachable());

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

        try (HistoryRepository repository = new HistoryRepository(MONGO_URI, DB_NAME, COLLECTION_NAME)) {
            HistoryContent saved = repository.saveHistory(
                    quest,
                    "createQuest",
                    "dungeon_master",
                    HistoryStatus.SUCCESS
            );

            Assert.assertNotNull(saved.getId());
            Assert.assertEquals("Quest", saved.getClassName());
            Assert.assertEquals("dungeon_master", saved.getActor());
            Assert.assertEquals(HistoryStatus.SUCCESS, saved.getStatus());

            Optional<Document> found = repository.findById(saved.getId());
            Assert.assertTrue(found.isPresent());
            Assert.assertEquals("Quest", found.get().getString("className"));
            Assert.assertEquals("createQuest", found.get().getString("methodName"));

            List<Document> successQuests = repository.findByClassNameAndStatus("Quest", HistoryStatus.SUCCESS);
            Assert.assertFalse(successQuests.isEmpty());
        }
    }

    @Test
    public void testDefaultActorAndFindByNullIdNegative() {
        Assume.assumeTrue("MongoDB is not running on localhost:27017, skipping DB test", isMongoReachable());

        Quest quest = new Quest();
        quest.setTitle("Тестовый квест");

        try (HistoryRepository repository = new HistoryRepository(MONGO_URI, DB_NAME, COLLECTION_NAME)) {
            HistoryContent saved = repository.saveHistory(quest, "updateQuest", null, HistoryStatus.FAULT);
            Assert.assertEquals(Constants.DEFAULT_ACTOR, saved.getActor());

            Optional<Document> notFound = repository.findById(null);
            Assert.assertFalse(notFound.isPresent());
        }
    }
}