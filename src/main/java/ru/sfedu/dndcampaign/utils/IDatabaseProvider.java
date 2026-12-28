package ru.sfedu.dndcampaign.utils;

import ru.sfedu.dndcampaign.model.Node;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IDatabaseProvider {
    void initDataSource() throws Exception;
    void saveRecord(Node node) throws Exception;
    boolean updateRecord(Node node) throws Exception;
    boolean deleteRecord(UUID id) throws Exception;
    Optional<Node> getRecordById(UUID id) throws Exception;
    List<Node> getAllRecords() throws Exception;
    void close() throws Exception;
}