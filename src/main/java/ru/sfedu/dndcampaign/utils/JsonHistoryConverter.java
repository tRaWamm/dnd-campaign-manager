package ru.sfedu.dndcampaign.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JsonHistoryConverter {
    private static final Logger log = LogManager.getLogger(JsonHistoryConverter.class);
    private final ObjectMapper mapper;

    public JsonHistoryConverter() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public Map<String, Object> objectToMap(Object entity) {
        log.debug("objectToMap[0]: converting entity of class {}",
                entity == null ? "null" : entity.getClass().getSimpleName());
        if (entity == null) {
            log.error("Cannot convert null entity to Map");
            throw new IllegalArgumentException("Entity must not be null");
        }
        try {
            Map<String, Object> map = mapper.convertValue(entity, new TypeReference<>() {});
            log.debug("objectToMap[1]: converted successfully, keys count={}", map.size());
            return map;
        } catch (Exception ex) {
            log.error("Failed to convert object to Map: {}", ex.getMessage(), ex);
            throw new IllegalStateException("Failed to convert object to Map", ex);
        }
    }

    public String objectToJson(Object entity) {
        log.debug("objectToJson[0]: serializing entity of class {}",
                entity == null ? "null" : entity.getClass().getSimpleName());
        if (entity == null) {
            log.error("Cannot serialize null entity to JSON");
            throw new IllegalArgumentException("Entity must not be null");
        }
        try {
            String json = mapper.writeValueAsString(entity);
            log.debug("objectToJson[1]: JSON length={}", json.length());
            return json;
        } catch (Exception ex) {
            log.error("Failed to serialize object to JSON: {}", ex.getMessage(), ex);
            throw new IllegalStateException("Failed to serialize object to JSON", ex);
        }
    }

    protected <T> List<T> jsonArrayToObjectList(List<Map<String, Object>> map, Class<T> tClass) {
        log.debug("jsonArrayToObjectList[0]: converting {} items to {}",
                map == null ? 0 : map.size(), tClass != null ? tClass.getSimpleName() : "null");
        try {
            CollectionType listType = mapper.getTypeFactory()
                    .constructCollectionType(ArrayList.class, tClass);
            List<T> objects = mapper.convertValue(map, listType);
            log.debug("jsonArrayToObjectList[1]: restored {} objects", objects.size());
            return objects;
        } catch (Exception ex) {
            log.error("jsonArrayToObjectList failed: {}", ex.getMessage(), ex);
            throw new ClassCastException(ex.getMessage());
        }
    }
}