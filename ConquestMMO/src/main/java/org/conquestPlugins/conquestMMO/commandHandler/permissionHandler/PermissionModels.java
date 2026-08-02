package org.conquestPlugins.conquestMMO.commandHandler.permissionHandler;

/**
 * 🔐	PermissionModels
 * Enum of all permission nodes used in ConquestMMO.
 */
public enum PermissionModels {

    // ─────────────────────────────────────────────
    // 🎮 User Permissions
    // ─────────────────────────────────────────────

    USER_BASECOMMAND("conquestmmo.user.basecommand"),
    USER_HELP("conquestmmo.user.help"),
    USER_ALL("conquestmmo.user.*"),

    // ─────────────────────────────────────────────
    // 🛠️ Admin Permissions
    // ─────────────────────────────────────────────

    ADMIN_BASE("conquestmmo.admin"),
    ADMIN_HELP("conquestmmo.admin.help"),
    ADMIN_RELOAD("conquestmmo.admin.reload"),
    ADMIN_NOTIFY_UPDATE("conquestmmo.admin.notify.update"),
    ADMIN_ALL("conquestmmo.admin.*"),

    // ─────────────────────────────────────────────
    // 🏰 Global Wildcard
    // ─────────────────────────────────────────────

    ALL("conquestmmo.*");

    private final String node;

    PermissionModels(String node) {
        this.node = node;
    }

    /**
     * Returns the full permission node.
     */
    public String getNode() {
        return node;
    }

    @Override
    public String toString() {
        return node;
    }
}