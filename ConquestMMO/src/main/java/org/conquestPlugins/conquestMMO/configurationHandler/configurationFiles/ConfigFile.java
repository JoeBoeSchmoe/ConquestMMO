package org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles;

import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ⚙️	ConfigFile
 * Loads, validates, and provides access to config.yml.
 */
public final class ConfigFile {

    private static YamlConfiguration config;
    private static File file;

    private ConfigFile() {
        // Utility class — prevent instantiation
    }

    /**
     * Loads or creates config.yml from the plugin's data folder.
     */
    public static void load() {
        ConquestMMO plugin = plugin();
        Logger log = plugin.getLogger();

        try {
            File dataFolder = plugin.getDataFolder();

            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                log.warning("⚠️\tFailed to create plugin data folder: " + dataFolder.getAbsolutePath());
            }

            file = new File(dataFolder, "config.yml");

            if (!file.exists()) {
                try (InputStream inputStream = plugin.getResource("config.yml")) {
                    if (inputStream != null) {
                        Files.copy(inputStream, file.toPath());
                        log.info("📄\tCreated default config.yml");
                    } else {
                        log.warning("⚠️\tMissing embedded config.yml resource in plugin jar!");
                    }
                }
            }

            config = YamlConfiguration.loadConfiguration(file);
            log.info("✅\tLoaded config.yml successfully.");

            checkAll();
        } catch (Exception e) {
            log.log(Level.SEVERE, "❌\tFailed to load config.yml.", e);
        }
    }

    /**
     * Reloads config.yml from disk.
     */
    public static void reload() {
        load();
    }

    /**
     * Validates all required config.yml keys.
     */
    private static void checkAll() {
        Logger log = plugin().getLogger();

        log.info("🔍\tValidating config.yml structure...");

        check("general.chat-prefix");
        check("general.world-restrictions.enabled");
        check("general.world-restrictions.allowed-worlds");
        check("general.command-aliases");

        check("general.cooldowns.command-delay-ms");
        check("general.cooldowns.gui-delay-ms");
        check("general.cooldowns.interaction-delay-ms");

        check("general.notify-update.enabled");
        check("general.notify-update.notify-on-join");
        check("general.notify-update.check-interval-minutes");
        check("general.notify-update.version-url");
        check("general.notify-update.download-url");

        check("gui.idle-timeout.enabled");
        check("gui.idle-timeout.timeout-seconds");
        check("gui.idle-timeout.check-interval-seconds");

        check("integrations.placeholderapi.enabled");
        check("integrations.vault.enabled");
    }

    /**
     * Warns if a required config.yml key is missing.
     */
    private static void check(String path) {
        if (!contains(path)) {
            plugin().getLogger().warning("⚠️\tMissing config.yml key: '" + path + "'");
        }
    }

    public static YamlConfiguration getConfig() {
        return config;
    }

    public static File getFile() {
        return file;
    }

    public static boolean contains(String path) {
        return config != null && config.contains(path);
    }

    public static String getString(String path) {
        return config != null ? config.getString(path) : null;
    }

    public static String getString(String path, String def) {
        return config != null ? config.getString(path, def) : def;
    }

    public static boolean getBoolean(String path, boolean def) {
        return config != null ? config.getBoolean(path, def) : def;
    }

    public static int getInt(String path, int def) {
        return config != null ? config.getInt(path, def) : def;
    }

    public static long getLong(String path, long def) {
        return config != null ? config.getLong(path, def) : def;
    }

    public static double getDouble(String path, double def) {
        return config != null ? config.getDouble(path, def) : def;
    }

    public static List<String> getStringList(String path) {
        return config != null ? config.getStringList(path) : List.of();
    }

    // ---------------------------------------------------------------------
    // General Settings
    // ---------------------------------------------------------------------

    public static String getChatPrefix() {
        return getString(
                "general.chat-prefix",
                "<dark_gray>[<gold>ConquestMMO<dark_gray>]<gray> "
        );
    }

    public static boolean isWorldRestrictionsEnabled() {
        return getBoolean("general.world-restrictions.enabled", false);
    }

    public static Set<String> getAllowedWorlds() {
        Set<String> worlds = new LinkedHashSet<>();

        for (String worldName : getStringList("general.world-restrictions.allowed-worlds")) {
            if (worldName == null || worldName.isBlank()) {
                continue;
            }

            worlds.add(normalizeWorldName(worldName));
        }

        return Set.copyOf(worlds);
    }

    public static List<String> getCommandAliases() {
        return List.copyOf(getStringList("general.command-aliases"));
    }

    // ---------------------------------------------------------------------
    // Cooldown Settings
    // ---------------------------------------------------------------------

    public static long getCommandCooldownMs() {
        return Math.max(0L, getLong("general.cooldowns.command-delay-ms", 500L));
    }

    public static long getGuiCooldownMs() {
        return Math.max(0L, getLong("general.cooldowns.gui-delay-ms", 250L));
    }

    public static long getInteractionCooldownMs() {
        return Math.max(0L, getLong("general.cooldowns.interaction-delay-ms", 250L));
    }

    // ---------------------------------------------------------------------
    // GUI Settings
    // ---------------------------------------------------------------------

    public static boolean isGuiIdleTimeoutEnabled() {
        return getBoolean("gui.idle-timeout.enabled", true);
    }

    /**
     * Gets the configured GUI idle timeout.
     * <p>
     * Returns 0 when idle timeout is disabled.
     *
     * @return Timeout in seconds.
     */
    public static int getGuiIdleTimeoutSeconds() {
        if (!isGuiIdleTimeoutEnabled()) {
            return 0;
        }

        return Math.max(0, getInt("gui.idle-timeout.timeout-seconds", 60));
    }

    /**
     * Gets how often the GUI timeout task should check open menus.
     *
     * @return Check interval in seconds.
     */
    public static int getGuiIdleTimeoutCheckIntervalSeconds() {
        return Math.max(1, getInt("gui.idle-timeout.check-interval-seconds", 5));
    }

    /**
     * Gets the GUI idle timeout in server ticks.
     * <p>
     * 20 ticks = 1 second.
     *
     * @return Timeout in ticks.
     */
    public static long getGuiIdleTimeoutTicks() {
        return getGuiIdleTimeoutSeconds() * 20L;
    }

    /**
     * Gets the GUI idle timeout check interval in server ticks.
     * <p>
     * 20 ticks = 1 second.
     *
     * @return Check interval in ticks.
     */
    public static long getGuiIdleTimeoutCheckIntervalTicks() {
        return getGuiIdleTimeoutCheckIntervalSeconds() * 20L;
    }

    // ---------------------------------------------------------------------
    // Update Notification Settings
    // ---------------------------------------------------------------------

    public static boolean isUpdateNotifyEnabled() {
        return !getBoolean("general.notify-update.enabled", true);
    }

    public static boolean isUpdateNotifyOnJoin() {
        return getBoolean("general.notify-update.notify-on-join", true);
    }

    public static long getUpdateCheckIntervalMinutes() {
        return Math.max(1L, getLong("general.notify-update.check-interval-minutes", 60L));
    }

    public static String getUpdateVersionUrl() {
        return getString("general.notify-update.version-url", "");
    }

    public static String getUpdateDownloadUrl() {
        return getString("general.notify-update.download-url", "");
    }

    // ---------------------------------------------------------------------
    // Integration Settings
    // ---------------------------------------------------------------------

    public static boolean isPlaceholderAPIEnabled() {
        return getBoolean("integrations.placeholderapi.enabled", true);
    }

    public static boolean isVaultEnabled() {
        return getBoolean("integrations.vault.enabled", true);
    }

    // ---------------------------------------------------------------------
    // World Restriction Utility
    // ---------------------------------------------------------------------

    public static boolean isWorldAllowed(World world) {
        if (world == null) {
            return false;
        }

        return isWorldAllowed(world.getName());
    }

    public static boolean isWorldAllowed(String worldName) {
        if (!isWorldRestrictionsEnabled()) {
            return true;
        }

        if (worldName == null || worldName.isBlank()) {
            return false;
        }

        return getAllowedWorlds().contains(normalizeWorldName(worldName));
    }

    private static String normalizeWorldName(String worldName) {
        return worldName.toLowerCase(Locale.ROOT).trim();
    }

    private static ConquestMMO plugin() {
        ConquestMMO plugin = ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException("ConquestMMO instance is not available yet.");
        }

        return plugin;
    }
}