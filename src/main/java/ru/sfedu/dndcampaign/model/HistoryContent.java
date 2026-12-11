package ru.sfedu.dndcampaign.model;

import ru.sfedu.dndcampaign.Constants;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class HistoryContent {
    private UUID id;
    private String className;
    private Instant createdDate;
    private String actor;
    private String methodName;
    private Map<String, Object> object;
    private HistoryStatus status;

    public HistoryContent() {
        this.id = UUID.randomUUID();
        this.createdDate = Instant.now();
        this.actor = Constants.DEFAULT_ACTOR;
    }

    public HistoryContent(UUID id,
                          String className,
                          Instant createdDate,
                          String actor,
                          String methodName,
                          Map<String, Object> object,
                          HistoryStatus status) {
        this.id = id != null ? id : UUID.randomUUID();
        this.className = className;
        this.createdDate = createdDate != null ? createdDate : Instant.now();
        this.actor = (actor != null && !actor.isBlank()) ? actor : Constants.DEFAULT_ACTOR;
        this.methodName = methodName;
        this.object = object;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Map<String, Object> getObject() {
        return object;
    }

    public void setObject(Map<String, Object> object) {
        this.object = object;
    }

    public HistoryStatus getStatus() {
        return status;
    }

    public void setStatus(HistoryStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HistoryContent that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}