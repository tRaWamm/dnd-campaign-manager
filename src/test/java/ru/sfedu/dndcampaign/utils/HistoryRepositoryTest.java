package ru.sfedu.dndcampaign.utils;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.bson.Document;
import org.junit.After;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.dndcampaign.Constants;
import ru.sfedu.dndcampaign.TestBase;
import ru.sfedu.dndcampaign.model.HistoryContent;
import ru.sfedu.dndcampaign.model.HistoryStatus;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.Quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HistoryRepositoryTest extends TestBase {

    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "dnd_campaign_history_test";
    private static final String COLLECTION_NAME = "history_content";

    private HistoryRepository repository;
    private List<UUID> createdIds;

    @Before
    public void setUp() {
        createdIds = new ArrayList<>();
        Assume.assumeTrue("MongoDB is not available on " + MONGO_URI, isMongoAvailable());
        repository = new HistoryRepository(MONGO_URI, DB_NAME, COLLECTION_NAME);
    }

    @After
    public void tearDown() {
        if (repository != null) {
            try {
                repository.deleteByIds(createdIds);
            } catch (Exception ex) {
                // не роняем teardown, если Mongo уже недоступна
            } finally {
                repository.close();
            }
        }
    }

    private boolean isMongoAvailable() {
        try (MongoClient client = MongoClients.create(MONGO_URI)) {
            client.getDatabase(DB_NAME).runCommand(new Document("ping", 1));
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Test
    public void testSaveAndFindHistoryPositive() {
        Quest quest = createQuest();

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
        Quest quest = createQuest();

        HistoryContent saved = repository.saveHistory(quest, "updateQuest", null, HistoryStatus.FAULT);
        createdIds.add(saved.getId());

        Assert.assertEquals(Constants.DEFAULT_ACTOR, saved.getActor());

        Optional<Document> nullResult = repository.findById(null);
        Assert.assertFalse(nullResult.isPresent());

        Optional<Document> missingResult = repository.findById(UUID.randomUUID());
        Assert.assertFalse(missingResult.isPresent());
    }

    @Test
    public void testFindAllPositive() {
        Quest quest = createQuest();
        HistoryContent saved = repository.saveHistory(quest, "findAllCheck", "tester", HistoryStatus.SUCCESS);
        createdIds.add(saved.getId());

        List<Document> all = repository.findAll();
        Assert.assertTrue(all.stream().anyMatch(d -> saved.getId().toString().equals(d.getString("_id"))));
    }

    @Test
    public void testFindByActorPositive() {
        Npc npc = createNpc();
        HistoryContent saved = repository.saveHistory(npc, "createNpc", "unique_actor_123", HistoryStatus.SUCCESS);
        createdIds.add(saved.getId());

        List<Document> found = repository.findByActor("unique_actor_123");
        Assert.assertTrue(found.stream().anyMatch(d -> saved.getId().toString().equals(d.getString("_id"))));
    }

    @Test
    public void testFindByActorBlankNegative() {
        Assert.assertTrue(repository.findByActor("   ").isEmpty());
        Assert.assertTrue(repository.findByActor(null).isEmpty());
    }

    @Test
    public void testFindByClassNameBlankNegative() {
        Assert.assertTrue(repository.findByClassNameAndStatus("   ", HistoryStatus.SUCCESS).isEmpty());
        Assert.assertTrue(repository.findByClassNameAndStatus(null, null).isEmpty());
    }

    @Test
    public void testDeleteByIdsPositive() {
        Quest q1 = createQuest();
        Quest q2 = createQuest();
        HistoryContent s1 = repository.saveHistory(q1, "deleteCheck", "tester", HistoryStatus.SUCCESS);
        HistoryContent s2 = repository.saveHistory(q2, "deleteCheck", "tester", HistoryStatus.SUCCESS);
        createdIds.add(s1.getId());
        createdIds.add(s2.getId());

        long deleted = repository.deleteByIds(List.of(s1.getId(), s2.getId()));
        Assert.assertEquals(2L, deleted);

        Assert.assertFalse(repository.findById(s1.getId()).isPresent());
        Assert.assertFalse(repository.findById(s2.getId()).isPresent());
    }

    @Test
    public void testDeleteByIdsEmptyAndNullNegative() {
        Assert.assertEquals(0L, repository.deleteByIds(null));
        Assert.assertEquals(0L, repository.deleteByIds(List.of()));
    }

    @Test
    public void testSaveHistoryWithNullEntityNegative() {
        HistoryContent saved = repository.saveHistory(null, "nullEntity", null, HistoryStatus.FAULT);
        createdIds.add(saved.getId());

        Assert.assertEquals("Unknown", saved.getClassName());
        Assert.assertTrue(saved.getObject().isEmpty());
        Assert.assertEquals(Constants.DEFAULT_ACTOR, saved.getActor());
    }

    @Test
    public void testSaveHistoryWithBlankMethodNameNegative() {
        Quest quest = createQuest();
        HistoryContent saved = repository.saveHistory(quest, "   ", "tester", HistoryStatus.SUCCESS);
        createdIds.add(saved.getId());

        Assert.assertEquals("unknown", saved.getMethodName());
    }
}