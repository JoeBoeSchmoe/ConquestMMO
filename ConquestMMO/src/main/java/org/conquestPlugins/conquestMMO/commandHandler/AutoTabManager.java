package org.conquestPlugins.conquestMMO.commandHandler;

import org.bukkit.command.CommandSender;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionManager;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionModels;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * 🔄	AutoTabManager
 * Provides context-aware tab suggestions for conquestmmo commands.
 */
public final class AutoTabManager {

    private static final String ADMIN_ROUTE = "admin";

    private static final Map<String, String> ROOT_ALIASES = createRootAliases();

    private static final List<String> ROOT_COMMANDS = List.of(
            "help",
            "admin"
    );

    private static final List<String> ADMIN_SUBCOMMANDS = List.of(
            "help",
            "reload"
    );

    private AutoTabManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Gets tab suggestions based on command context and sender permissions.
     * <p></p>
     * Supported:
     * /conquestmmo <tab>
     * /conquestmmo admin <tab>
     *
     * @param sender command sender
     * @param args   command arguments
     * @return filtered tab suggestions
     */
    public static List<String> getSuggestions(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length == 0) {
            return List.of();
        }

        if (args.length == 1) {
            return getRootSuggestions(sender, args[0]);
        }

        String rootCommand = ROOT_ALIASES.getOrDefault(normalize(args[0]), "");

        if (args.length == 2 && rootCommand.equals(ADMIN_ROUTE)) {
            return getAdminSuggestions(sender, args[1]);
        }

        return List.of();
    }

    /**
     * Gets root command suggestions.
     */
    private static List<String> getRootSuggestions(CommandSender sender, String input) {
        List<String> suggestions = new ArrayList<>();

        if (PermissionManager.has(sender, PermissionModels.USER_HELP)) {
            suggestions.add("help");
        }

        if (hasAnyAdminAccess(sender)) {
            suggestions.add("admin");
        }

        return partialMatch(input, suggestions);
    }

    /**
     * Gets admin subcommand suggestions.
     */
    private static List<String> getAdminSuggestions(CommandSender sender, String input) {
        if (!hasAnyAdminAccess(sender)) {
            return List.of();
        }

        List<String> suggestions = new ArrayList<>();

        if (PermissionManager.has(sender, PermissionModels.ADMIN_HELP)) {
            suggestions.add("help");
        }

        if (PermissionManager.has(sender, PermissionModels.ADMIN_RELOAD)) {
            suggestions.add("reload");
        }

        return partialMatch(input, suggestions);
    }

    /**
     * Checks whether sender has any admin command access.
     */
    private static boolean hasAnyAdminAccess(CommandSender sender) {
        return PermissionManager.has(sender, PermissionModels.ADMIN_BASE)
                || PermissionManager.has(sender, PermissionModels.ADMIN_HELP)
                || PermissionManager.has(sender, PermissionModels.ADMIN_RELOAD)
                || PermissionManager.has(sender, PermissionModels.ADMIN_ALL)
                || PermissionManager.has(sender, PermissionModels.ALL);
    }

    /**
     * Filters suggestions by partial input.
     */
    private static List<String> partialMatch(String input, List<String> options) {
        String needle = normalize(input);
        List<String> matches = new ArrayList<>();

        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(needle)) {
                matches.add(option);
            }
        }

        matches.sort(String::compareToIgnoreCase);
        return matches;
    }

    private static String normalize(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        return input.trim().toLowerCase(Locale.ROOT);
    }

    private static Map<String, String> createRootAliases() {
        Map<String, String> aliases = new HashMap<>();

        aliases.put("help", "help");
        aliases.put("h", "help");

        aliases.put("admin", "admin");
        aliases.put("a", "admin");

        return Map.copyOf(aliases);
    }
}