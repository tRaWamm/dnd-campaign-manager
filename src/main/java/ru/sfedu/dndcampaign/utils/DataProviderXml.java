package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.NodeRecord;
import ru.sfedu.dndcampaign.model.NodeRecordList;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

public class DataProviderXml implements IDataProvider {
    private static final Logger log = LogManager.getLogger(DataProviderXml.class);

    private final PropertiesConfigUtil configUtil;
    private final NodeRecordMapper mapper;
    private final Serializer serializer;
    private String filePath;

    public DataProviderXml() {
        this.configUtil = new PropertiesConfigUtil();
        this.mapper = new NodeRecordMapper();
        this.serializer = new Persister();
    }

    public DataProviderXml(String filePath) {
        this.configUtil = new PropertiesConfigUtil();
        this.mapper = new NodeRecordMapper();
        this.serializer = new Persister();
        this.filePath = filePath;
    }

    @Override
    public void initDataSource() throws Exception {
        log.debug("initDataSource[0]: initializing XML data source");
        if (filePath == null || filePath.isBlank()) {
            Properties props = configUtil.loadProperties();
            this.filePath = props.getProperty("xml.nodes.file");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalStateException("xml.nodes.file is not configured");
        }
        Path path = Paths.get(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        if (!Files.exists(path)) {
            serializer.write(new NodeRecordList(), new File(filePath));
            log.info("initDataSource[1]: created empty XML file {}", filePath);
        }
        log.info("initDataSource[2]: XML data source ready at {}", filePath);
    }

    private void ensureInitialized() {
        if (filePath == null) {
            try {
                initDataSource();
            } catch (Exception ex) {
                throw new IllegalStateException("XML data source is not initialized", ex);
            }
        }
    }

    @Override
    public void saveRecord(Node node) throws Exception {
        log.debug("saveRecord[0]: saving node class={}", node == null ? "null" : node.getClass().getSimpleName());
        ensureInitialized();
        if (node == null) {
            throw new IllegalArgumentException("Node must not be null");
        }
        NodeRecord record = mapper.toRecord(node);
        List<NodeRecord> all = readAllRecords();
        all.removeIf(r -> record.getId().equals(r.getId()));
        all.add(record);
        writeAllRecords(all);
        log.info("saveRecord[1]: saved node id={} type={}", record.getId(), record.getType());
    }

    @Override
    public boolean deleteRecord(UUID id) throws Exception {
        log.debug("deleteRecord[0]: id={}", id);
        ensureInitialized();
        if (id == null) {
            return false;
        }
        List<NodeRecord> all = readAllRecords();
        boolean removed = all.removeIf(r -> id.toString().equals(r.getId()));
        if (removed) {
            writeAllRecords(all);
            log.info("deleteRecord[1]: deleted node id={}", id);
        } else {
            log.debug("deleteRecord[2]: node id={} not found", id);
        }
        return removed;
    }

    @Override
    public Optional<Node> getRecordById(UUID id) throws Exception {
        log.debug("getRecordById[0]: id={}", id);
        ensureInitialized();
        if (id == null) {
            return Optional.empty();
        }
        return readAllRecords().stream()
                .filter(r -> id.toString().equals(r.getId()))
                .findFirst()
                .map(mapper::fromRecord);
    }

    @Override
    public List<Node> getAllRecords() throws Exception {
        log.debug("getAllRecords[0]: reading all nodes");
        ensureInitialized();
        List<Node> result = new ArrayList<>();
        for (NodeRecord r : readAllRecords()) {
            result.add(mapper.fromRecord(r));
        }
        log.info("getAllRecords[1]: loaded {} nodes", result.size());
        return result;
    }

    private List<NodeRecord> readAllRecords() throws Exception {
        try {
            NodeRecordList list = serializer.read(NodeRecordList.class, new File(filePath));
            return list.getRecords() != null ? list.getRecords() : new ArrayList<>();
        } catch (Exception ex) {
            log.error("readAllRecords failed: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    private void writeAllRecords(List<NodeRecord> records) throws Exception {
        try {
            serializer.write(new NodeRecordList(records), new File(filePath));
        } catch (Exception ex) {
            log.error("writeAllRecords failed: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}