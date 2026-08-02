package org.conquestPlugins.conquestMMO.commandHandler.subcommandHandler;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionManager;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionModels;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.AdminMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.GeneralMessageModels;

import java.util.Map;

/**
 * 🛠️	AdminCommandsManager
 * Handles all /conquestmmo admin subcommands.
 */
public final class AdminCommandsManager {

    private AdminCommandsManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Routes admin subcommands.
     *
     * Current supported commands:
     * - /conquestmmo admin help
     * - /conquestmmo admin reload
     */
    public static boolean handle(CommandSender sender, String subcommand, String[] args) {
        if (sender == null || subcommand == null || subcommand.isBlank()) {
            return true;
        }

        return switch (subcommand) {
            case "help" -> handleHelp(sender, args);
            case "reload" -> handleReload(sender);
            case "gui" -> handleGui(sender);
            /*
             * ============================================================
             * 🧪 Temporary GUI Testing
             *
             * Used during development to verify the reusable GUI framework.
             * Uncomment whenever GUI framework changes need to be tested.
             *
             * case "gui" -> handleGui(sender);
             * ============================================================
             */

            default -> {
                MessageResponseManager.send(sender, AdminMessageModels.USAGE_HINT);
                yield true;
            }
        };
    }

    /**
     * Handles:
     * /conquestmmo admin help
     * /conquestmmo admin help <page>
     */
    private static boolean handleHelp(CommandSender sender, String[] args) {
        if (!PermissionManager.has(sender, PermissionModels.ADMIN_HELP)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        int page = parsePage(args);

        MessageResponseManager.send(
                sender,
                AdminMessageModels.ADMIN_HELP,
                Map.of(),
                page
        );

        return true;
    }

    /**
     * Handles:
     * /conquestmmo admin reload
     */
    private static boolean handleReload(CommandSender sender) {
        if (!PermissionManager.has(sender, PermissionModels.ADMIN_RELOAD)) {
            MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
            return true;
        }

        ConquestMMO.getInstance().reload();

        MessageResponseManager.send(
                sender,
                AdminMessageModels.PLUGIN_RELOADED
        );

        return true;
    }

    /*
     * ============================================================
     * 🧪 Temporary GUI Testing
     *
     * This command was used while developing the reusable GUI
     * framework. It intentionally remains here (commented out)
     * for future framework maintenance.
     *
     * private static boolean handleGui(CommandSender sender) {
     *     if (!PermissionManager.has(sender, PermissionModels.ADMIN_BASE)) {
     *         MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
     *         return true;
     *     }
     *
     *     if (!(sender instanceof Player player)) {
     *         MessageResponseManager.send(sender, GeneralMessageModels.NOT_PLAYER);
     *         return true;
     *     }
     *
     *     ConquestMMO plugin = ConquestMMO.getInstance();
     *
     *     if (plugin == null || plugin.getOpenGUIManager() == null) {
     *         MessageResponseManager.send(sender, AdminMessageModels.USAGE_HINT);
     *         return true;
     *     }
     *
     *     plugin.getOpenGUIManager().openExampleMenu(player);
     *     return true;
     * }
     * ============================================================
     */

    private static boolean handleGui(CommandSender sender) {
          if (!PermissionManager.has(sender, PermissionModels.ADMIN_BASE)) {
              MessageResponseManager.send(sender, GeneralMessageModels.NO_PERMISSION);
              return true;
          }

          if (!(sender instanceof Player player)) {
              MessageResponseManager.send(sender, GeneralMessageModels.NOT_PLAYER);
              return true;
          }

          ConquestMMO plugin = ConquestMMO.getInstance();

          if (plugin == null || plugin.getOpenGUIManager() == null) {
              MessageResponseManager.send(sender, AdminMessageModels.USAGE_HINT);
              return true;
         }

          plugin.getOpenGUIManager().openExampleMenu(player);
          return true;
    }

    /**
     * Parses optional page number from:
     * /conquestmmo admin help <page>
     * <p>
     * Since CommandManager strips the first "admin" argument,
     * this manager receives:
     * [help, 2]
     */
    private static int parsePage(String[] args) {
        if (args == null || args.length < 2) {
            return 1;
        }

        try {
            return Math.max(1, Integer.parseInt(args[1]));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }
}