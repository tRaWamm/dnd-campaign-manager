package ru.sfedu.dndcampaign.cli;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.dndcampaign.DndCampaignClient;
import ru.sfedu.dndcampaign.model.Location;
import ru.sfedu.dndcampaign.model.Node;
import ru.sfedu.dndcampaign.model.Npc;
import ru.sfedu.dndcampaign.model.NpcStatus;
import ru.sfedu.dndcampaign.model.Quest;
import ru.sfedu.dndcampaign.model.QuestStatus;
import ru.sfedu.dndcampaign.utils.DatabaseProviderJdbc;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

public class DndCampaignCli {
    private static final Logger log = LogManager.getLogger(DndCampaignCli.class);

    private final DatabaseProviderJdbc provider;
    private final DndCampaignClient client;
    private final Scanner scanner;

    public DndCampaignCli() throws Exception {
        this.provider = new DatabaseProviderJdbc();
        this.provider.initDataSource();
        this.client = new DndCampaignClient();
        this.scanner = new Scanner(System.in);
        log.info("DndCampaignCli initialized");
    }

    public static void main(String[] args) {
        try {
            DndCampaignCli cli = new DndCampaignCli();
            cli.run();
        } catch (Exception ex) {
            log.error("CLI failed to start: {}", ex.getMessage(), ex);
            System.err.println("Failed to start CLI: " + ex.getMessage());
        }
    }

    public void run() {
        printHelp();
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();
            if (line == null || line.isBlank()) {
                continue;
            }
            String[] parts = line.trim().split("\\s+", 2);
            Optional<CliCommand> commandOpt = CliCommand.fromString(parts[0]);
            if (commandOpt.isEmpty()) {
                System.out.println("Unknown command: " + parts[0] + ". Type 'help' for list.");
                continue;
            }
            CliCommand command = commandOpt.get();
            String argsLine = parts.length > 1 ? parts[1] : "";
            try {
                boolean shouldExit = handle(command, argsLine);
                if (shouldExit) {
                    break;
                }
            } catch (Exception ex) {
                log.error("Command '{}' failed: {}", command.getCommandName(), ex.getMessage(), ex);
                System.out.println("Error: " + ex.getMessage());
            }
        }
        close();
    }

    private boolean handle(CliCommand command, String argsLine) throws Exception {
        switch (command) {
            case CREATE_NPC -> createNpc(argsLine);
            case CREATE_LOCATION -> createLocation(argsLine);
            case CREATE_QUEST -> createQuest(argsLine);
            case FIND -> find(argsLine);
            case LIST -> list();
            case DELETE -> delete(argsLine);
            case FILTER -> filter(argsLine);
            case HELP -> printHelp();
            case EXIT -> {
                System.out.println("Bye!");
                return true;
            }
        }
        return false;
    }

    private void createNpc(String argsLine) throws Exception {
        String[] args = argsLine.split("\\s+");
        if (args.length < 3) {
            System.out.println("Usage: create-npc <name> <race> <level>");
            return;
        }
        String name = args[0];
        String race = args[1];
        int level = Integer.parseInt(args[2]);
        Npc npc = new Npc(UUID.randomUUID(), name, "Created via CLI",
                NpcStatus.ALIVE, race, "Neutral", level, "Adventurer");
        provider.saveRecord(npc);
        System.out.println("Created NPC: " + npc.getId() + " name=" + npc.getName() + " race=" + npc.getRace() + " level=" + npc.getLevel());
    }

    private void createLocation(String argsLine) throws Exception {
        String[] args = argsLine.split("\\s+");
        if (args.length < 3) {
            System.out.println("Usage: create-location <name> <x> <y>");
            return;
        }
        String name = args[0];
        int x = Integer.parseInt(args[1]);
        int y = Integer.parseInt(args[2]);
        Location loc = new Location(UUID.randomUUID(), name, "Created via CLI", x, y);
        provider.saveRecord(loc);
        System.out.println("Created Location: " + loc.getId() + " name=" + loc.getName() + " x=" + loc.getX() + " y=" + loc.getY());
    }

    private void createQuest(String argsLine) throws Exception {
        String[] args = argsLine.split("\\s+");
        if (args.length < 2) {
            System.out.println("Usage: create-quest <name> <title>");
            return;
        }
        String name = args[0];
        String title = args[1];
        Quest quest = new Quest(UUID.randomUUID(), name, "Created via CLI", title,
                QuestStatus.ACTIVE, 100, 1, "Side");
        provider.saveRecord(quest);
        System.out.println("Created Quest: " + quest.getId() + " name=" + quest.getName() + " title=" + quest.getTitle());
    }

    private void find(String argsLine) throws Exception {
        String idStr = argsLine.trim();
        if (idStr.isBlank()) {
            System.out.println("Usage: find <id>");
            return;
        }
        UUID id = UUID.fromString(idStr);
        Optional<Node> found = provider.getRecordById(id);
        if (found.isPresent()) {
            System.out.println("Found: " + describe(found.get()));
        } else {
            System.out.println("Not found: " + id);
        }
    }

    private void list() throws Exception {
        List<Node> all = provider.getAllRecords();
        if (all.isEmpty()) {
            System.out.println("No records.");
            return;
        }
        for (int i = 0; i < all.size(); i++) {
            System.out.println((i + 1) + ". " + describe(all.get(i)));
        }
    }

    private void delete(String argsLine) throws Exception {
        String idStr = argsLine.trim();
        if (idStr.isBlank()) {
            System.out.println("Usage: delete <id>");
            return;
        }
        UUID id = UUID.fromString(idStr);
        boolean deleted = provider.deleteRecord(id);
        System.out.println(deleted ? "Deleted: " + id : "Not found: " + id);
    }

    private void filter(String argsLine) throws Exception {
        String regex = argsLine.trim();
        if (regex.isBlank()) {
            System.out.println("Usage: filter <regex>");
            return;
        }
        List<Node> all = provider.getAllRecords();
        List<Node> filtered = client.filterNodesByRegex(all, regex);
        if (filtered.isEmpty()) {
            System.out.println("No matches for regex: " + regex);
            return;
        }
        for (Node n : filtered) {
            System.out.println("- " + describe(n));
        }
    }

    private void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  create-npc <name> <race> <level>");
        System.out.println("  create-location <name> <x> <y>");
        System.out.println("  create-quest <name> <title>");
        System.out.println("  find <id>");
        System.out.println("  list");
        System.out.println("  delete <id>");
        System.out.println("  filter <regex>");
        System.out.println("  help");
        System.out.println("  exit");
    }

    private String describe(Node node) {
        if (node instanceof Npc npc) {
            return "Npc{id=" + npc.getId() + ", name='" + npc.getName() + "', race='" + npc.getRace() + "', level=" + npc.getLevel() + "}";
        }
        if (node instanceof Location loc) {
            return "Location{id=" + loc.getId() + ", name='" + loc.getName() + "', x=" + loc.getX() + ", y=" + loc.getY() + "}";
        }
        if (node instanceof Quest q) {
            return "Quest{id=" + q.getId() + ", name='" + q.getName() + "', title='" + q.getTitle() + "'}";
        }
        return node.getClass().getSimpleName() + "{id=" + node.getId() + ", name='" + node.getName() + "'}";
    }

    private void close() {
        try {
            provider.close();
            scanner.close();
            log.info("DndCampaignCli closed");
        } catch (Exception ex) {
            log.error("Failed to close CLI resources: {}", ex.getMessage(), ex);
        }
    }
}