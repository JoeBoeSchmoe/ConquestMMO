package org.conquestPlugins.conquestMMO.commandHandler.permissionHandler;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

/**
 * 🔐	PermissionManager
 * Checks command sender permissions using PermissionModels.
 */
public final class PermissionManager {

    private PermissionManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Checks if a sender has the given permission model.
     * <p>
     * Allows:
     * - Console
     * - Operators
     * - Direct permission node
     * - Wildcard parent permissions
     * <p>
     * Example:
     * conquestmmo.admin.reload
     * <p>
     * Can be satisfied by:
     * conquestmmo.admin.reload
     * conquestmmo.admin.*
     * conquestmmo.*
     *
     * @param sender     command sender
     * @param permission permission model
     * @return true if allowed
     */
    public static boolean has(CommandSender sender, PermissionModels permission) {
        if (sender == null || permission == null) {
            return false;
        }

        return has(sender, permission.getNode());
    }

    /**
     * Checks if a sender has a raw permission node.
     * <p>
     * This is useful for future dynamically generated permissions,
     * while still reusing the same wildcard-parent logic.
     *
     * @param sender command sender
     * @param node   permission node
     * @return true if allowed
     */
    public static boolean has(CommandSender sender, String node) {
        if (sender == null || node == null || node.isBlank()) {
            return false;
        }

        if (sender instanceof ConsoleCommandSender) {
            return true;
        }

        if (sender.isOp()) {
            return true;
        }

        String normalizedNode = node.trim().toLowerCase();

        if (sender.hasPermission(normalizedNode)) {
            return true;
        }

        return hasWildcardParent(sender, normalizedNode);
    }

    /**
     * Checks wildcard parent permissions.
     * <p>
     * Example:
     * conquestmmo.admin.reload
     * <p>
     * Checks:
     * conquestmmo.*
     * conquestmmo.admin.*
     */
    private static boolean hasWildcardParent(CommandSender sender, String node) {
        String[] parts = node.split("\\.");

        if (parts.length <= 1) {
            return false;
        }

        StringBuilder current = new StringBuilder();

        for (int index = 0; index < parts.length - 1; index++) {
            if (index > 0) {
                current.append(".");
            }

            current.append(parts[index]);

            String wildcardNode = current + ".*";

            if (sender.hasPermission(wildcardNode)) {
                return true;
            }
        }

        return false;
    }
}