package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.NodeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

public class DatabaseProviderJdbc implements IDatabaseProvider {
    private static final Logger log = LogManager.getLogger(DatabaseProviderJdbc.class);

    private final PropertiesConfigUtil configUtil;
    private final NodeRecordMapper mapper;
    private String url;
    private String user;
    private String password;
    private String driver;
    private Connection connection;

    public DatabaseProviderJdbc() {
        this.configUtil = new PropertiesConfigUtil();
        this.mapper = new NodeRecordMapper();
    }

    public DatabaseProviderJdbc(String url, String user, String password, String driver) {
        this.configUtil = new PropertiesConfigUtil();
        this.mapper = new NodeRecordMapper();
        this.url = url;
        this.user = user;
        this.password = password;
        this.driver = driver;
    }

    @Override
    public void initDataSource() throws Exception {
        log.debug("initDataSource[0]: initializing JDBC data source");
        if (url == null || url.isBlank()) {
            Properties props = configUtil.loadProperties();
            this.url = props.getProperty("db.url");
            this.user = props.getProperty("db.user");
            this.password = props.getProperty("db.password");
            this.driver = props.getProperty("db.driver");
            String platform = props.getProperty("db.platform", "h2");
            log.info("initDataSource[1]: platform={}, url={}", platform, url);
        }
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("db.url is not configured");
        }
        if (driver != null && !driver.isBlank()) {
            try {
                Class.forName(driver);
                log.debug("initDataSource[2]: driver loaded: {}", driver);
            } catch (ClassNotFoundException ex) {
                log.error("initDataSource[3]: driver not found: {}", driver, ex);
                throw new IllegalStateException("JDBC driver not found: " + driver, ex);
            }
        }
        this.connection = DriverManager.getConnection(url, user, password);
        log.info("initDataSource[4]: connection established to {}", url);
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String ddl = """
                CREATE TABLE IF NOT EXISTS nodes (
                    id VARCHAR(36) PRIMARY KEY,
                    type VARCHAR(32),
                    name VARCHAR(255),
                    description VARCHAR(1024),
                    npc_status VARCHAR(32),
                    race VARCHAR(64),
                    alignment VARCHAR(64),
                    level INT,
                    class_name VARCHAR(64),
                    x INT,
                    y INT,
                    title VARCHAR(255),
                    quest_status VARCHAR(32),
                    experience_reward INT,
                    required_level INT,
                    quest_type VARCHAR(64),
                    faction_type VARCHAR(64),
                    influence INT
                )
                """;
        try (Statement st = connection.createStatement()) {
            st.execute(ddl);
            log.debug("createTableIfNotExists[0]: table 'nodes' is ready");
        } catch (SQLException ex) {
            log.error("createTableIfNotExists[1]: failed: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    private void ensureInitialized() {
        if (connection == null) {
            try {
                initDataSource();
            } catch (Exception ex) {
                throw new IllegalStateException("JDBC data source is not initialized", ex);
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
        NodeRecord r = mapper.toRecord(node);
        String sql = """
                MERGE INTO nodes (id, type, name, description, npc_status, race, alignment, level, class_name,
                                  x, y, title, quest_status, experience_reward, required_level, quest_type,
                                  faction_type, influence)
                KEY (id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bindRecord(ps, r);
            ps.executeUpdate();
            log.info("saveRecord[1]: saved node id={} type={}", r.getId(), r.getType());
        } catch (SQLException ex) {
            log.error("saveRecord[2]: failed for id={}: {}", r.getId(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public boolean updateRecord(Node node) throws Exception {
        log.debug("updateRecord[0]: updating node class={}", node == null ? "null" : node.getClass().getSimpleName());
        ensureInitialized();
        if (node == null) {
            throw new IllegalArgumentException("Node must not be null");
        }
        NodeRecord r = mapper.toRecord(node);
        String sql = """
                UPDATE nodes SET type=?, name=?, description=?, npc_status=?, race=?, alignment=?, level=?,
                    class_name=?, x=?, y=?, title=?, quest_status=?, experience_reward=?, required_level=?,
                    quest_type=?, faction_type=?, influence=?
                WHERE id=?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, r.getType());
            ps.setString(2, r.getName());
            ps.setString(3, r.getDescription());
            ps.setString(4, r.getNpcStatus());
            ps.setString(5, r.getRace());
            ps.setString(6, r.getAlignment());
            ps.setInt(7, r.getLevel());
            ps.setString(8, r.getClassName());
            ps.setInt(9, r.getX());
            ps.setInt(10, r.getY());
            ps.setString(11, r.getTitle());
            ps.setString(12, r.getQuestStatus());
            ps.setInt(13, r.getExperienceReward());
            ps.setInt(14, r.getRequiredLevel());
            ps.setString(15, r.getQuestType());
            ps.setString(16, r.getFactionType());
            ps.setInt(17, r.getInfluence());
            ps.setString(18, r.getId());
            int updated = ps.executeUpdate();
            log.info("updateRecord[1]: updated {} row(s) for id={}", updated, r.getId());
            return updated > 0;
        } catch (SQLException ex) {
            log.error("updateRecord[2]: failed for id={}: {}", r.getId(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public boolean deleteRecord(UUID id) throws Exception {
        log.debug("deleteRecord[0]: id={}", id);
        ensureInitialized();
        if (id == null) {
            return false;
        }
        String sql = "DELETE FROM nodes WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            int deleted = ps.executeUpdate();
            log.info("deleteRecord[1]: deleted {} row(s) for id={}", deleted, id);
            return deleted > 0;
        } catch (SQLException ex) {
            log.error("deleteRecord[2]: failed for id={}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public Optional<Node> getRecordById(UUID id) throws Exception {
        log.debug("getRecordById[0]: id={}", id);
        ensureInitialized();
        if (id == null) {
            return Optional.empty();
        }
        String sql = "SELECT * FROM nodes WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NodeRecord r = mapRow(rs);
                    Node node = mapper.fromRecord(r);
                    log.info("getRecordById[1]: found node id={} type={}", id, r.getType());
                    return Optional.of(node);
                }
            }
            log.debug("getRecordById[2]: node id={} not found", id);
            return Optional.empty();
        } catch (SQLException ex) {
            log.error("getRecordById[3]: failed for id={}: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }

    @Override
    public List<Node> getAllRecords() throws Exception {
        log.debug("getAllRecords[0]: reading all nodes");
        ensureInitialized();
        List<Node> result = new ArrayList<>();
        String sql = "SELECT * FROM nodes";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapper.fromRecord(mapRow(rs)));
            }
        } catch (SQLException ex) {
            log.error("getAllRecords[1]: failed: {}", ex.getMessage(), ex);
            throw ex;
        }
        log.info("getAllRecords[2]: loaded {} nodes", result.size());
        return result;
    }

    @Override
    public void close() throws Exception {
        log.debug("close[0]: closing JDBC connection");
        if (connection != null && !connection.isClosed()) {
            connection.close();
            log.info("close[1]: connection closed");
        }
    }

    private void bindRecord(PreparedStatement ps, NodeRecord r) throws SQLException {
        ps.setString(1, r.getId());
        ps.setString(2, r.getType());
        ps.setString(3, r.getName());
        ps.setString(4, r.getDescription());
        ps.setString(5, r.getNpcStatus());
        ps.setString(6, r.getRace());
        ps.setString(7, r.getAlignment());
        ps.setInt(8, r.getLevel());
        ps.setString(9, r.getClassName());
        ps.setInt(10, r.getX());
        ps.setInt(11, r.getY());
        ps.setString(12, r.getTitle());
        ps.setString(13, r.getQuestStatus());
        ps.setInt(14, r.getExperienceReward());
        ps.setInt(15, r.getRequiredLevel());
        ps.setString(16, r.getQuestType());
        ps.setString(17, r.getFactionType());
        ps.setInt(18, r.getInfluence());
    }

    private NodeRecord mapRow(ResultSet rs) throws SQLException {
        NodeRecord r = new NodeRecord();
        r.setId(rs.getString("id"));
        r.setType(rs.getString("type"));
        r.setName(rs.getString("name"));
        r.setDescription(rs.getString("description"));
        r.setNpcStatus(rs.getString("npc_status"));
        r.setRace(rs.getString("race"));
        r.setAlignment(rs.getString("alignment"));
        r.setLevel(rs.getInt("level"));
        r.setClassName(rs.getString("class_name"));
        r.setX(rs.getInt("x"));
        r.setY(rs.getInt("y"));
        r.setTitle(rs.getString("title"));
        r.setQuestStatus(rs.getString("quest_status"));
        r.setExperienceReward(rs.getInt("experience_reward"));
        r.setRequiredLevel(rs.getInt("required_level"));
        r.setQuestType(rs.getString("quest_type"));
        r.setFactionType(rs.getString("faction_type"));
        r.setInfluence(rs.getInt("influence"));
        return r;
    }
}