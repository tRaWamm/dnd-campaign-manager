package ru.sfedu.dndcampaign;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.model.Node;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class DndCampaignClient {
    private static final Logger log = LogManager.getLogger(DndCampaignClient.class);

    public DndCampaignClient() {
        log.debug("DndCampaignClient[0]: starting application.........");
    }

    public void logBasicSystemInfo() {
        log.info("Launching the application...");
        log.info("Operating System: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        log.info("JRE: " + System.getProperty("java.version"));
        log.info("Java Launched From: " + System.getProperty("java.home"));
        log.info("Class Path: " + System.getProperty("java.class.path"));
        log.info("Library Path: " + System.getProperty("java.library.path"));
        log.info("User Home Directory: " + System.getProperty("user.home"));
        log.info("User Working Directory: " + System.getProperty("user.dir"));
        log.info("Test INFO logging.");
    }

    public <T extends Node> List<T> filterNodesByRegex(List<T> nodes, String regex) {
        log.debug("filterNodesByRegex[0]: regex='{}', inputSize={}",
                regex, nodes == null ? 0 : nodes.size());
        if (nodes == null || regex == null || regex.isBlank()) {
            log.debug("filterNodesByRegex[1]: invalid input, returning empty list");
            return List.of();
        }
        Pattern pattern = Pattern.compile(regex);
        List<T> filtered = nodes.stream()
                .filter(node -> node != null && node.getName() != null)
                .filter(node -> pattern.matcher(node.getName()).matches())
                .collect(Collectors.toList());
        log.debug("filterNodesByRegex[2]: filtered count={}", filtered.size());
        return filtered;
    }
}