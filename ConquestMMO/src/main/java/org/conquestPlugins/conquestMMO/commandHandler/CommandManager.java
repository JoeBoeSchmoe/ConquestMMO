package org.conquestPlugins.conquestMMO.commandHandler;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionManager;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionModels;
import org.conquestPlugins.conquestMMO.commandHandler.subcommandHandler.AdminCommandsManager;
import org.conquestPlugins.conquestMMO.commandHandler.subcommandHandler.UserCommandsManager;
import org.conquestPlugins.conquestMMO.cooldownHandler.CommandCooldownManager;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.AdminMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.GeneralMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.UserMessageModels;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * 🧭	CommandManager
 * Central executor and tab completer for /conquestmmo and its aliases.
 * <p>
 * Routes:
 * - /conquestmmo <user-command>
 * - /conquestmmo admin <admin-command>
 */
public final class CommandManager implements CommandExecutor, TabCompleter {

    private static final String ADMIN_ROUTE = "admin";

    private static final Map<String, String> ROOT_ALIASES = createRootAliases();
    private static final Map<String, String> USER_ALIASES = createUserAliases();
    private static final Map<String, String> ADMIN_ALIASES = createAdminAliases();

    /**
     * User commands that require an in-game player.
     * <p>
     * Current default commands are console-safe, so this starts empty.
     * Future examples:
     * - "menu"
     * - "gui"
     * - "inspect"
     */
    private static final Set<String> PLAYER_ONLY_USER_COMMANDS = Set.of();

    /**
     * Admin commands that require an in-game player.
     * <p>
     * Current default admin commands are console-safe, so this starts empty.
     * Future examples:
     * - "wand"
     * - "debugitem"
     */
    private static final Set<String> PLAYER_ONLY_ADMIN_COMMANDS = Set.of(
            "gui"
    );

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String @NotNull [] args
    ) {
        if (!PermissionManager.has(sender, PermissionModels.USER_BASECOMMAND)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        if (!passesCommandCooldown(sender)) {
            return true;
        }

        if (args.length == 0) {
            MessageResponseManager.send(sender, UserMessageModels.USAGE_HINT);
            return true;
        }

        String rootInput = normalize(args[0]);
        String rootCommand = ROOT_ALIASES.get(rootInput);

        if (rootCommand == null) {
            MessageResponseManager.send(sender, GeneralMessageModels.UNKNOWN_COMMAND);
            return true;
        }

        if (rootCommand.equals(ADMIN_ROUTE)) {
            return routeAdminCommand(sender, args);
        }

        return routeUserCommand(sender, rootCommand, args);
    }

    /**
     * Routes normal user commands.
     */
    private boolean routeUserCommand(CommandSender sender, String subcommand, String[] args) {
        String userCommand = USER_ALIASES.getOrDefault(normalize(subcommand), subcommand);

        if (requiresPlayer(sender, userCommand, PLAYER_ONLY_USER_COMMANDS)) {
            return true;
        }

        PermissionModels requiredPermission = getUserPermission(userCommand);

        if (!PermissionManager.has(sender, requiredPermission)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        return UserCommandsManager.handle(sender, userCommand, args);
    }

    /**
     * Routes admin commands.
     */
    private boolean routeAdminCommand(CommandSender sender, String[] args) {
        if (!hasAnyAdminAccess(sender)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        if (args.length < 2) {
            MessageResponseManager.send(sender, AdminMessageModels.USAGE_HINT);
            return true;
        }

        String adminInput = normalize(args[1]);
        String adminCommand = ADMIN_ALIASES.get(adminInput);

        if (adminCommand == null) {
            MessageResponseManager.send(sender, AdminMessageModels.USAGE_HINT);
            return true;
        }

        if (requiresPlayer(sender, adminCommand, PLAYER_ONLY_ADMIN_COMMANDS)) {
            return true;
        }

        PermissionModels requiredPermission = getAdminPermission(adminCommand);

        if (!PermissionManager.has(sender, requiredPermission)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        String[] adminArgs = stripFirstArg(args);
        return AdminCommandsManager.handle(sender, adminCommand, adminArgs);
    }

    /**
     * Applies command cooldowns only to players.
     */
    private boolean passesCommandCooldown(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            return true;
        }

        if (CommandCooldownManager.tryUse(player.getUniqueId())) {
            return true;
        }

        if (CommandCooldownManager.trySendCooldownResponse(player.getUniqueId())) {
            MessageResponseManager.send(
                    player,
                    GeneralMessageModels.COMMAND_ON_COOLDOWN,
                    Map.of("cooldown", String.valueOf(CommandCooldownManager.getRemaining(player.getUniqueId())))
            );
        }

        return false;
    }

    /**
     * Blocks console from using commands listed as player-only.
     */
    private boolean requiresPlayer(CommandSender sender, String command, Set<String> playerOnlyCommands) {
        if (sender instanceof Player) {
            return false;
        }

        if (!playerOnlyCommands.contains(command)) {
            return false;
        }

        MessageResponseManager.send(sender, GeneralMessageModels.NOT_PLAYER);
        return true;
    }

    /**
     * Gets required permission for user commands.
     */
    private PermissionModels getUserPermission(String subcommand) {
        return switch (subcommand) {
            case "help" -> PermissionModels.USER_HELP;
            default -> PermissionModels.USER_BASECOMMAND;
        };
    }

    /**
     * Gets required permission for admin commands.
     */
    private PermissionModels getAdminPermission(String subcommand) {
        return switch (subcommand) {
            case "help" -> PermissionModels.ADMIN_HELP;
            case "reload" -> PermissionModels.ADMIN_RELOAD;
            default -> PermissionModels.ADMIN_BASE;
        };
    }

    /**
     * Checks whether the sender has any admin-level access.
     */
    private boolean hasAnyAdminAccess(CommandSender sender) {
        return PermissionManager.has(sender, PermissionModels.ADMIN_BASE)
                || PermissionManager.has(sender, PermissionModels.ADMIN_HELP)
                || PermissionManager.has(sender, PermissionModels.ADMIN_RELOAD)
                || PermissionManager.has(sender, PermissionModels.ADMIN_ALL)
                || PermissionManager.has(sender, PermissionModels.ALL);
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String @NotNull [] args
    ) {
        return AutoTabManager.getSuggestions(sender, args);
    }

    private static Map<String, String> createRootAliases() {
        Map<String, String> aliases = new HashMap<>();

        aliases.put("help", "help");
        aliases.put("h", "help");

        aliases.put("admin", "admin");
        aliases.put("a", "admin");

        return Map.copyOf(aliases);
    }

    private static Map<String, String> createUserAliases() {
        Map<String, String> aliases = new HashMap<>();

        aliases.put("help", "help");
        aliases.put("h", "help");

        return Map.copyOf(aliases);
    }

    private static Map<String, String> createAdminAliases() {
        Map<String, String> aliases = new HashMap<>();

        aliases.put("help", "help");
        aliases.put("h", "help");

        aliases.put("reload", "reload");
        aliases.put("r", "reload");

        aliases.put("gui", "gui");
        aliases.put("menu", "gui");
        aliases.put("openmenu", "gui");
        aliases.put("examplegui", "gui");

        return Map.copyOf(aliases);
    }

    private static List<String> filterSuggestions(List<String> suggestions, String input) {
        String normalizedInput = normalize(input);
        List<String> filtered = new ArrayList<>();

        for (String suggestion : suggestions) {
            if (suggestion.toLowerCase(Locale.ROOT).startsWith(normalizedInput)) {
                filtered.add(suggestion);
            }
        }

        return filtered;
    }

    private static String normalize(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        return input.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Turns:
     * [admin, reload]
     * <p>
     * Into:
     * [reload]
     */
    private static String[] stripFirstArg(String[] args) {
        if (args.length <= 1) {
            return new String[0];
        }

        String[] stripped = new String[args.length - 1];
        System.arraycopy(args, 1, stripped, 0, stripped.length);
        return stripped;
    }
}