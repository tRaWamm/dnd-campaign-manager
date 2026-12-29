package ru.sfedu.dndcampaign.cli;

import java.util.Arrays;
import java.util.Optional;

public enum CliCommand {
    CREATE_NPC("create-npc"),
    CREATE_LOCATION("create-location"),
    CREATE_QUEST("create-quest"),
    FIND("find"),
    LIST("list"),
    DELETE("delete"),
    FILTER("filter"),
    HELP("help"),
    EXIT("exit");

    private final String commandName;

    CliCommand(String commandName) {
        this.commandName = commandName;
    }

    public String getCommandName() {
        return commandName;
    }

    public static Optional<CliCommand> fromString(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String normalized = input.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(c -> c.commandName.equals(normalized))
                .findFirst();
    }
}