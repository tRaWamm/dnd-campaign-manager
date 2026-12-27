package ru.sfedu.dndcampaign.utils;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import ru.sfedu.dndcampaign.Constants;
import ru.sfedu.dndcampaign.model.HistoryContent;
import ru.sfedu.dndcampaign.model.HistoryStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;

public class HistoryRepository implements AutoCloseable {
    private static final Logger log = LogManager.getLogger(HistoryRepository.class);
    private final MongoClient mongoClient;
    private final MongoCollection<Document> collection;
    private final JsonHistoryConverter converter;

    public HistoryRepository(String mongoUri, String dbName, String collectionName) {
        log.debug("HistoryRepository[0]: uri={}, db={}, collection={}", mongoUri, dbName, collectionName);
        this.mongoClient = MongoClients.create(mongoUri);
        MongoDatabase database = this.mongoClient.getDatabase(dbName);
        this.collection = database.getCollection(collectionName);
        this.converter = new JsonHistoryConverter();
        log.info("HistoryRepository initialized for collection '{}'", collectionName);
    }

    public <T> HistoryContent saveHistory(T entity, String methodName, String actor, HistoryStatus status) {
        log.debug("saveHistory[0]: methodName={}, actor={}, status={}", methodName, actor, status);
        String resolvedActor = (actor != null && !actor.isBlank()) ? actor : Constants.DEFAULT_ACTOR;
        String className = entity != null ? entity.getClass().getSimpleName() : "Unknown";
        Map<String, Object> snapshot = entity != null ? converter.objectToMap(entity) : Map.of();

        HistoryContent historyContent = new HistoryContent(
                UUID.randomUUID(),
                className,
                Instant.now(),
                resolvedActor,
                methodName,
                snapshot,
                status
        );

        try {
            Document doc = new Document()
                    .append("_id", historyContent.getId().toString())
                    .append("className", historyContent.getClassName())
                    .append("createdDate", historyContent.getCreatedDate().toString())
                    .append("actor", historyContent.getActor())
                    .append("methodName", historyContent.getMethodName())
                    .append("object", historyContent.getObject())
                    .append("status", historyContent.getStatus().name());

            collection.insertOne(doc);
            log.info("Saved history record id={} for class={} method={}",
                    historyContent.getId(), className, methodName);
            return historyContent;
        } catch (Exception ex) {
            log.error("Failed to insert history document into MongoDB: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    public Optional<Document> findById(UUID id) {
        log.debug("findById[0]: id={}", id);
        if (id == null) {
            log.debug("findById[1]: id is null, returning Optional.empty()");
            return Optional.empty();
        }
        try {
            Document doc = collection.find(Filters.eq("_id", id.toString())).first();
            return Optional.ofNullable(doc);
        } catch (Exception ex) {
            log.error("Error finding history by id {}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }

    public List<Document> findByClassNameAndStatus(String className, HistoryStatus status) {
        log.debug("findByClassNameAndStatus[0]: className={}, status={}", className, status);
        try {
            List<Document> rawDocs = new ArrayList<>();
            collection.find(Filters.eq("className", className)).into(rawDocs);
            return rawDocs.stream()
                    .filter(doc -> status == null || status.name().equals(doc.getString("status")))
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.error("Error querying history for class {}: {}", className, ex.getMessage(), ex);
            throw ex;
        }
    }

    public long deleteByIds(List<UUID> ids) {
        log.debug("deleteByIds[0]: count={}", ids == null ? 0 : ids.size());
        if (ids == null || ids.isEmpty()) {
            return 0L;
        }
        List<String> stringIds = ids.stream()
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .collect(Collectors.toList());
        if (stringIds.isEmpty()) {
            return 0L;
        }
        try {
            long deletedCount = collection.deleteMany(Filters.in("_id", stringIds)).getDeletedCount();
            log.info("Deleted {} history records from '{}'", deletedCount, collection.getNamespace().getCollectionName());
            return deletedCount;
        } catch (Exception ex) {
            log.error("Failed to delete history records: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public void close() {
        log.debug("Closing MongoClient connection");
        mongoClient.close();
    }
}