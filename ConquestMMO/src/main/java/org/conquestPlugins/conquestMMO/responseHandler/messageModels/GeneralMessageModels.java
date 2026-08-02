package org.conquestPlugins.conquestMMO.responseHandler.messageModels;

/**
 * 💬	GeneralMessageModels
 * Enum keys for referencing structured GeneralMessages.yml paths.
 * <p></p>
 * These are shared/common messages used across user commands,
 * admin commands, console checks, cooldown checks, GUI checks,
 * interaction checks, and permission checks.
 */
public enum GeneralMessageModels {

    // ⛔ Sender checks
    NOT_PLAYER("general-not-player"),

    // 🌀 Command routing
    UNKNOWN_COMMAND("general-unknown-command"),

    // ⏱️ Cooldowns
    COMMAND_ON_COOLDOWN("general-command-on-cooldown"),
    GUI_ON_COOLDOWN("general-gui-on-cooldown"),
    INTERACTION_ON_COOLDOWN("general-interaction-on-cooldown"),

    // 🚫 Permissions
    NO_PERMISSION("general-no-permission");

    private final String path;

    GeneralMessageModels(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}