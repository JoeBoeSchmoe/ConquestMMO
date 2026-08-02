package org.conquestPlugins.conquestMMO.commandHandler.subcommandHandler;

import org.bukkit.command.CommandSender;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionManager;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionModels;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.GeneralMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.UserMessageModels;

import java.util.Map;

/**
 * 🎮	UserCommandsManager
 * Handles all non-admin /conquestmmo subcommands.
 */
public final class UserCommandsManager {

    private UserCommandsManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Routes user subcommands.
     *
     * Current supported commands:
     * - /conquestmmo help
     *
     * @param sender     command sender
     * @param subcommand normalized subcommand
     * @param args       full original command args
     * @return true when handled
     */
    public static boolean handle(CommandSender sender, String subcommand, String[] args) {
        if (sender == null || subcommand == null || subcommand.isBlank()) {
            return true;
        }

        return switch (subcommand) {
            case "help" -> handleHelp(sender, args);
            default -> {
                MessageResponseManager.send(sender, GeneralMessageModels.UNKNOWN_COMMAND);
                yield true;
            }
        };
    }

    /**
     * Handles:
     * /conquestmmo help
     * /conquestmmo help <page>
     */
    private static boolean handleHelp(CommandSender sender, String[] args) {
        if (!PermissionManager.has(sender, PermissionModels.USER_HELP)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        int page = parsePage(args, 1);

        MessageResponseManager.send(
                sender,
                UserMessageModels.USER_HELP,
                Map.of(),
                page
        );

        return true;
    }

    /**
     * Parses optional page number from:
     * /conquestmmo help <page>
     */
    private static int parsePage(String[] args, int defaultPage) {
        if (args == null || args.length < 2) {
            return defaultPage;
        }

        try {
            return Math.max(1, Integer.parseInt(args[1]));
        } catch (NumberFormatException ignored) {
            return defaultPage;
        }
    }
}