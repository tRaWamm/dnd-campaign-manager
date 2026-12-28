package ru.sfedu.dndcampaign.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.model.Faction;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.NodeRecord;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;

import java.util.UUID;

public class NodeRecordMapper {
    private static final Logger log = LogManager.getLogger(NodeRecordMapper.class);

    public NodeRecord toRecord(Node node) {
        log.debug("toRecord[0]: node class={}", node == null ? "null" : node.getClass().getSimpleName());
        if (node == null) {
            throw new IllegalArgumentException("Node must not be null");
        }
        NodeRecord r = new NodeRecord();
        r.setId(node.getId().toString());
        r.setName(node.getName());
        r.setDescription(node.getDescription());

        if (node instanceof Npc npc) {
            r.setType("npc");
            r.setNpcStatus(npc.getStatus() == null ? null : npc.getStatus().name());
            r.setRace(npc.getRace());
            r.setAlignment(npc.getAlignment());
            r.setLevel(npc.getLevel());
            r.setClassName(npc.getClassName());
        } else if (node instanceof Location loc) {
            r.setType("location");
            r.setX(loc.getX());
            r.setY(loc.getY());
        } else if (node instanceof Quest q) {
            r.setType("quest");
            r.setTitle(q.getTitle());
            r.setQuestStatus(q.getStatus() == null ? null : q.getStatus().name());
            r.setExperienceReward(q.getExperienceReward());
            r.setRequiredLevel(q.getRequiredLevel());
            r.setQuestType(q.getQuestType());
        } else if (node instanceof Faction f) {
            r.setType("faction");
            r.setFactionType(f.getType());
            r.setInfluence(f.getInfluence());
        } else {
            r.setType("node");
        }
        return r;
    }

    public Node fromRecord(NodeRecord r) {
        log.debug("fromRecord[0]: type={}, id={}", r == null ? "null" : r.getType(), r == null ? "null" : r.getId());
        if (r == null) {
            throw new IllegalArgumentException("NodeRecord must not be null");
        }
        UUID id = r.getId() == null || r.getId().isBlank() ? UUID.randomUUID() : UUID.fromString(r.getId());
        String type = r.getType() == null ? "node" : r.getType();

        return switch (type) {
            case "npc" -> new Npc(id, r.getName(), r.getDescription(),
                    r.getNpcStatus() == null ? null : NpcStatus.valueOf(r.getNpcStatus()),
                    r.getRace(), r.getAlignment(), r.getLevel(), r.getClassName());
            case "location" -> new Location(id, r.getName(), r.getDescription(), r.getX(), r.getY());
            case "quest" -> new Quest(id, r.getName(), r.getDescription(), r.getTitle(),
                    r.getQuestStatus() == null ? null : QuestStatus.valueOf(r.getQuestStatus()),
                    r.getExperienceReward(), r.getRequiredLevel(), r.getQuestType());
            case "faction" -> new Faction(id, r.getName(), r.getDescription(), r.getFactionType(), r.getInfluence());
            default -> throw new IllegalArgumentException("Unknown node type: " + type);
        };
    }
}