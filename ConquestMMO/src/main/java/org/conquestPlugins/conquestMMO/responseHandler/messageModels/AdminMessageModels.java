package org.conquestPlugins.conquestMMO.responseHandler.messageModels;

/**
 * 🛠️	AdminMessageModels
 * Enum keys for referencing structured AdminMessages.yml paths.
 * <p></p>
 * These are admin-facing command messages used by admin commands,
 * reload commands, update notifications, and administrative feedback.
 */
public enum AdminMessageModels {

    // 💡 Usage / guidance
    USAGE_HINT("admin-usage-hint"),

    // 🛠️ Help page
    ADMIN_HELP("admin-help"),

    // 🔄 Reload feedback
    PLUGIN_RELOADED("admin-plugin-reloaded"),

    // 🔔 Update notifications
    UPDATE_AVAILABLE("admin-update-available");

    private final String path;

    AdminMessageModels(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}