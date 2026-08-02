package org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 📩	GeneralMessagesFile
 * Loads, validates, and provides access to MessagesConfiguration/GeneralMessages.yml.
 */
public final class GeneralMessagesFile {

    private static final String DIRECTORY_NAME = "MessagesConfiguration";
    private static final String FILE_NAME = "GeneralMessages.yml";
    private static final String RESOURCE_PATH = DIRECTORY_NAME + "/" + FILE_NAME;

    private static YamlConfiguration config;
    private static File file;

    private GeneralMessagesFile() {
        // Utility class — prevent instantiation
    }

    /**
     * Loads or creates GeneralMessages.yml from the plugin's data folder.
     */
    public static void load() {
        ConquestMMO plugin = plugin();
        Logger log = plugin.getLogger();

        try {
            File dataFolder = plugin.getDataFolder();

            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                log.warning("⚠️\tFailed to create plugin data folder: " + dataFolder.getAbsolutePath());
            }

            File messagesDirectory = new File(dataFolder, DIRECTORY_NAME);

            if (!messagesDirectory.exists() && !messagesDirectory.mkdirs()) {
                log.warning("⚠️\tFailed to create messages directory: " + messagesDirectory.getAbsolutePath());
            }

            file = new File(messagesDirectory, FILE_NAME);

            if (!file.exists()) {
                try (InputStream inputStream = plugin.getResource(RESOURCE_PATH)) {
                    if (inputStream != null) {
                        Files.copy(inputStream, file.toPath());
                        log.info("📄\tCreated default " + FILE_NAME);
                    } else {
                        log.warning("⚠️\tMissing embedded resource: " + RESOURCE_PATH);
                    }
                }
            }

            config = YamlConfiguration.loadConfiguration(file);
            log.info("✅\tLoaded " + FILE_NAME + " successfully.");

            checkAll();
        } catch (Exception e) {
            log.log(Level.SEVERE, "❌\tFailed to load " + FILE_NAME + ".", e);
        }
    }

    /**
     * Reloads GeneralMessages.yml from disk.
     */
    public static void reload() {
        load();
    }

    /**
     * Validates required general message keys and fields.
     */
    private static void checkAll() {
        Logger log = plugin().getLogger();

        log.info("🔍\tValidating " + FILE_NAME + " structure...");

        checkMessage("general-not-player");
        checkMessage("general-unknown-command");
        checkMessage("general-command-on-cooldown");
        checkMessage("general-no-permission");
    }

    /**
     * Validates one message block.
     */
    private static void checkMessage(String key) {
        String basePath = "messages." + key;

        check(basePath);

        check(basePath + ".text");
        check(basePath + ".hover");
        check(basePath + ".click");
        check(basePath + ".clickType");
        check(basePath + ".components");
        check(basePath + ".prefix");

        check(basePath + ".sound");
        check(basePath + ".sound.type");
        check(basePath + ".sound.volume");
        check(basePath + ".sound.pitch");

        check(basePath + ".particles");
        check(basePath + ".effects");

        check(basePath + ".bossbar");
        check(basePath + ".bossbar.text");
        check(basePath + ".bossbar.color");
        check(basePath + ".bossbar.overlay");
        check(basePath + ".bossbar.time");
        check(basePath + ".bossbar.progress");

        check(basePath + ".actionbar");
        check(basePath + ".actionbar.text");
        check(basePath + ".actionbar.duration");

        check(basePath + ".title");
        check(basePath + ".title.text");
        check(basePath + ".title.subtitle");
        check(basePath + ".title.timings");
        check(basePath + ".title.timings.fadeIn");
        check(basePath + ".title.timings.stay");
        check(basePath + ".title.timings.fadeOut");
    }

    /**
     * Warns if a required message key is missing.
     */
    private static void check(String path) {
        if (!containsRaw(path)) {
            plugin().getLogger().warning("⚠️\tMissing " + FILE_NAME + " key: '" + path + "'");
        }
    }

    public static YamlConfiguration getConfig() {
        return config;
    }

    public static File getFile() {
        return file;
    }

    /**
     * Gets a message section from messages.<path>.
     * <p>
     * Example:
     * GeneralMessagesFile.getSection("no-permission")
     * resolves to:
     * messages.no-permission
     */
    public static ConfigurationSection getSection(String path) {
        return config != null ? config.getConfigurationSection("messages." + path) : null;
    }

    /**
     * Checks if a message exists under messages.<path>.
     */
    public static boolean contains(String path) {
        return config != null && config.contains("messages." + path);
    }

    /**
     * Checks a raw full YAML path.
     */
    public static boolean containsRaw(String path) {
        return config != null && config.contains(path);
    }

    public static List<String> getText(String messageKey) {
        return config != null ? config.getStringList("messages." + messageKey + ".text") : List.of();
    }

    public static String getHover(String messageKey) {
        return getString(messageKey, "hover", "");
    }

    public static String getClick(String messageKey) {
        return getString(messageKey, "click", "");
    }

    public static String getClickType(String messageKey) {
        return getString(messageKey, "clickType", "NONE");
    }

    public static boolean usePrefix(String messageKey) {
        return config != null && config.getBoolean("messages." + messageKey + ".prefix", true);
    }

    private static String getString(String messageKey, String field, String def) {
        return config != null ? config.getString("messages." + messageKey + "." + field, def) : def;
    }

    private static ConquestMMO plugin() {
        ConquestMMO plugin = ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException("ConquestMMO instance is not available yet.");
        }

        return plugin;
    }
}