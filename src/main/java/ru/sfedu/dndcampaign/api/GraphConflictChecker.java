package ru.sfedu.dndcampaign.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class GraphConflictChecker {
    private static final Logger log = LogManager.getLogger(GraphConflictChecker.class);

    public List<String> findConflicts(List<Edge> edges) {
        log.debug("findConflicts[0]: scanning {} edges", edges == null ? 0 : edges.size());
        if (edges == null || edges.isEmpty()) {
            return List.of();
        }
        List<String> warnings = new ArrayList<>();

        edges.stream()
                .filter(e -> e.getSourceNode() instanceof Npc && e.getTargetNode() instanceof Quest)
                .forEach(e -> {
                    Npc npc = (Npc) e.getSourceNode();
                    Quest quest = (Quest) e.getTargetNode();
                    log.debug("Checking NPC-Quest relation: npcId={}, npcStatus={}, questStatus={}",
                            npc.getId(), npc.getStatus(), quest.getStatus());
                    if (npc.getStatus() == NpcStatus.DEAD && quest.getStatus() == QuestStatus.ACTIVE) {
                        String warning = String.format(
                                "Конфликт: мертвый NPC '%s' связан с активным квестом '%s'",
                                npc.getName(), quest.getTitle()
                        );
                        log.warn(warning);
                        warnings.add(warning);
                    }
                });

        List<Edge> enemyFactions = edges.stream()
                .filter(e -> e.getRelationType() == RelationType.ENEMY)
                .filter(e -> e.getSourceNode() instanceof Faction && e.getTargetNode() instanceof Faction)
                .toList();

        enemyFactions.forEach(enemyEdge -> {
            UUID factionA = enemyEdge.getSourceNode().getId();
            UUID factionB = enemyEdge.getTargetNode().getId();

            Set<UUID> npcsInA = getNpcIdsInFaction(edges, factionA);
            Set<UUID> npcsInB = getNpcIdsInFaction(edges, factionB);

            boolean hasExplicitNpcEnmity = edges.stream()
                    .filter(e -> e.getRelationType() == RelationType.ENEMY)
                    .anyMatch(e -> {
                        UUID s = e.getSourceNode().getId();
                        UUID t = e.getTargetNode().getId();
                        return (npcsInA.contains(s) && npcsInB.contains(t))
                                || (npcsInB.contains(s) && npcsInA.contains(t));
                    });

            if (!npcsInA.isEmpty() && !npcsInB.isEmpty() && !hasExplicitNpcEnmity) {
                String warning = String.format(
                        "Предупреждение: фракции '%s' и '%s' враждебны, но между их NPC нет связей ENEMY",
                        enemyEdge.getSourceNode().getName(), enemyEdge.getTargetNode().getName()
                );
                log.warn(warning);
                warnings.add(warning);
            }
        });

        log.debug("findConflicts[1]: found {} warnings", warnings.size());
        return warnings;
    }

    private Set<UUID> getNpcIdsInFaction(List<Edge> edges, UUID factionId) {
        return edges.stream()
                .filter(e -> e.getRelationType() == RelationType.BELONGS_TO)
                .filter(e -> e.getSourceNode() instanceof Npc)
                .filter(e -> e.getTargetNode() != null && e.getTargetNode().getId().equals(factionId))
                .map(e -> e.getSourceNode().getId())
                .collect(Collectors.toSet());
    }
}