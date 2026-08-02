package org.conquestPlugins.conquestMMO.responseHandler.messageModels;

/**
 * 📘	UserMessageModels
 * Enum keys for referencing structured UserMessages.yml paths.
 * <p></p>
 * These are player-facing command messages used by normal user commands.
 */
public enum UserMessageModels {

    // 💡 Usage / guidance
    USAGE_HINT("user-usage-hint"),

    // 📘 Help page
    USER_HELP("user-help");

    private final String path;

    UserMessageModels(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}