package org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.guiFiles;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.io.File;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧩	GUIExampleFile
 * Handles loading, validation, and access to GUIConfiguration/GUIExample.yml.
 * <p>
 * This file does not open inventories or handle GUI clicks.
 * It only manages the configuration data used by the GUI handler.
 */
public final class GUIExampleFile {

    private static final String RESOURCE_PATH = "GUIConfiguration/GUIExample.yml";

    private static File file;
    private static FileConfiguration config;

    private GUIExampleFile() {
        // Utility class.
    }

    /**
     * Loads GUIConfiguration/GUIExample.yml from the plugin data folder.
     * <p>
     * If the file does not exist, it is copied from plugin resources.
     */
    public static void load() {
        ConquestMMO plugin = ConquestMMO.getInstance();
        Logger log = plugin.getLogger();

        try {
            File folder = new File(plugin.getDataFolder(), "GUIConfiguration");

            if (!folder.exists() && !folder.mkdirs()) {
                log.warning("⚠️\tCould not create GUIConfiguration folder.");
            }

            file = new File(plugin.getDataFolder(), RESOURCE_PATH);

            if (!file.exists()) {
                plugin.saveResource(RESOURCE_PATH, false);
                log.info("📄\tCreated default GUIExample.yml.");
            }

            config = YamlConfiguration.loadConfiguration(file);

            validate();

            log.info("✅\tLoaded GUIExample.yml.");
        } catch (Exception e) {
            log.log(Level.SEVERE, "❌\tFailed to load GUIExample.yml.", e);
        }
    }

    /**
     * Reloads GUIConfiguration/GUIExample.yml.
     */
    public static void reload() {
        load();
    }

    /**
     * Performs lightweight validation for the base GUI format.
     * <p>
     * Runtime managers should still protect against bad slots,
     * missing items, and malformed sections.
     */
    private static void validate() {
        Logger log = ConquestMMO.getInstance().getLogger();

        if (config == null) {
            log.warning("⚠️\tGUIExample.yml validation skipped because config is null.");
            return;
        }

        if (!config.isConfigurationSection("menu")) {
            log.warning("⚠️\tGUIExample.yml is missing required section: menu");
            return;
        }

        int rows = getRows();

        if (rows < 1 || rows > 6) {
            log.warning("⚠️\tGUIExample.yml menu.rows should be between 1 and 6. Runtime will clamp this value.");
        }

        if (!config.isConfigurationSection("menu.responses")) {
            log.warning("⚠️\tGUIExample.yml is missing required section: menu.responses");
        }

        validateFillerResponse();
        validateButtonResponses();
        validateNavigationResponses();
        validateButtonSlots(rows);
        validateNavigationSlots();
    }

    /**
     * Validates the filler item's responseType.
     */
    private static void validateFillerResponse() {
        Logger log = ConquestMMO.getInstance().getLogger();

        if (!config.isConfigurationSection("menu.filler-item")) {
            log.warning("⚠️\tGUIExample.yml is missing section: menu.filler-item");
            return;
        }

        String responseType = config.getString("menu.filler-item.responseType", "");

        if (responseType.isBlank()) {
            log.warning("⚠️\tGUIExample.yml menu.filler-item.responseType is empty.");
            return;
        }

        if (hasResponse(responseType)) {
            log.warning("⚠️\tGUIExample.yml filler responseType '" + responseType + "' does not exist in menu.responses.");
        }
    }

    /**
     * Validates normal button response references.
     */
    private static void validateButtonResponses() {
        Logger log = ConquestMMO.getInstance().getLogger();
        ConfigurationSection buttons = config.getConfigurationSection("menu.buttons");

        if (buttons == null) {
            log.warning("⚠️\tGUIExample.yml is missing section: menu.buttons");
            return;
        }

        for (String buttonId : buttons.getKeys(false)) {
            String basePath = "menu.buttons." + buttonId;

            if (!config.getBoolean(basePath + ".enabled", true)) {
                continue;
            }

            String responseType = config.getString(basePath + ".responseType", buttonId);
            String noPermissionResponseType = config.getString(basePath + ".noPermissionResponseType", "no-permission");

            if (hasResponse(responseType)) {
                log.warning("⚠️\tGUIExample.yml button '" + buttonId + "' uses missing responseType '" + responseType + "'.");
            }

            if (hasResponse(noPermissionResponseType)) {
                log.warning("⚠️\tGUIExample.yml button '" + buttonId + "' uses missing noPermissionResponseType '" + noPermissionResponseType + "'.");
            }
        }
    }

    /**
     * Validates navigation response references.
     */
    private static void validateNavigationResponses() {
        Logger log = ConquestMMO.getInstance().getLogger();

        if (isNavigationEnabled()) {
            return;
        }

        ConfigurationSection navigation = config.getConfigurationSection("menu.navigation");

        if (navigation == null) {
            log.warning("⚠️\tGUIExample.yml has navigation enabled but is missing section: menu.navigation");
            return;
        }

        for (String navigationId : navigation.getKeys(false)) {
            if ("enabled".equalsIgnoreCase(navigationId)) {
                continue;
            }

            String basePath = "menu.navigation." + navigationId;

            if (!config.isConfigurationSection(basePath)) {
                continue;
            }

            if (!config.getBoolean(basePath + ".enabled", true)) {
                continue;
            }

            String responseType = config.getString(basePath + ".responseType", navigationId);
            String noPermissionResponseType = config.getString(basePath + ".noPermissionResponseType", "no-permission");

            if (hasResponse(responseType)) {
                log.warning("⚠️\tGUIExample.yml navigation '" + navigationId + "' uses missing responseType '" + responseType + "'.");
            }

            if (hasResponse(noPermissionResponseType)) {
                log.warning("⚠️\tGUIExample.yml navigation '" + navigationId + "' uses missing noPermissionResponseType '" + noPermissionResponseType + "'.");
            }
        }
    }

    /**
     * Validates normal button absolute slots.
     */
    private static void validateButtonSlots(int rows) {
        Logger log = ConquestMMO.getInstance().getLogger();
        ConfigurationSection buttons = config.getConfigurationSection("menu.buttons");

        if (buttons == null) {
            return;
        }

        int inventorySize = Math.max(1, Math.min(6, rows)) * 9;

        for (String buttonId : buttons.getKeys(false)) {
            String basePath = "menu.buttons." + buttonId;

            if (!config.getBoolean(basePath + ".enabled", true)) {
                continue;
            }

            int slot = config.getInt(basePath + ".slot", -1);

            if (slot < 0 || slot >= inventorySize) {
                log.warning("⚠️\tGUIExample.yml button '" + buttonId + "' has an out-of-bounds slot: " + slot);
            }
        }
    }

    /**
     * Validates navigation row-relative slots.
     */
    private static void validateNavigationSlots() {
        Logger log = ConquestMMO.getInstance().getLogger();

        if (isNavigationEnabled()) {
            return;
        }

        ConfigurationSection navigation = config.getConfigurationSection("menu.navigation");

        if (navigation == null) {
            return;
        }

        for (String navigationId : navigation.getKeys(false)) {
            if ("enabled".equalsIgnoreCase(navigationId)) {
                continue;
            }

            String basePath = "menu.navigation." + navigationId;

            if (!config.isConfigurationSection(basePath)) {
                continue;
            }

            if (!config.getBoolean(basePath + ".enabled", true)) {
                continue;
            }

            int slot = config.getInt(basePath + ".slot", -1);

            if (slot < 0 || slot > 8) {
                log.warning("⚠️\tGUIExample.yml navigation '" + navigationId + "' must use a row-relative slot between 0 and 8. Current: " + slot);
            }
        }
    }

    public static FileConfiguration getConfig() {
        return config;
    }

    public static File getFile() {
        return file;
    }

    public static String getTitle() {
        return config.getString("menu.title", "<dark_gray>Example Menu");
    }

    public static int getRows() {
        return config.getInt("menu.rows", 3);
    }

    public static int getClampedRows() {
        return Math.max(1, Math.min(6, getRows()));
    }

    public static int getInventorySize() {
        return getClampedRows() * 9;
    }

    public static boolean isFillerEnabled() {
        return config.getBoolean("menu.filler", true);
    }

    public static boolean isNavigationEnabled() {
        return !config.getBoolean("menu.navigation.enabled", true);
    }

    public static ConfigurationSection getFillerItemSection() {
        return config.getConfigurationSection("menu.filler-item");
    }

    public static String getFillerResponseType() {
        return config.getString("menu.filler-item.responseType", "filler");
    }

    public static ConfigurationSection getResponsesSection() {
        return config.getConfigurationSection("menu.responses");
    }

    public static ConfigurationSection getResponseSection(String responseType) {
        if (responseType == null || responseType.isBlank()) {
            return null;
        }

        return config.getConfigurationSection("menu.responses." + responseType);
    }

    public static boolean hasResponse(String responseType) {
        return getResponseSection(responseType) == null;
    }

    public static ConfigurationSection getButtonsSection() {
        return config.getConfigurationSection("menu.buttons");
    }

    public static ConfigurationSection getButtonSection(String buttonId) {
        if (buttonId == null || buttonId.isBlank()) {
            return null;
        }

        return config.getConfigurationSection("menu.buttons." + buttonId);
    }

    public static Set<String> getButtonIds() {
        ConfigurationSection buttons = getButtonsSection();

        if (buttons == null) {
            return Set.of();
        }

        return buttons.getKeys(false);
    }

    public static ConfigurationSection getNavigationSection() {
        return config.getConfigurationSection("menu.navigation");
    }

    public static ConfigurationSection getNavigationButtonSection(String navigationId) {
        if (navigationId == null || navigationId.isBlank()) {
            return null;
        }

        return config.getConfigurationSection("menu.navigation." + navigationId);
    }

    public static Set<String> getNavigationIds() {
        ConfigurationSection navigation = getNavigationSection();

        if (navigation == null) {
            return Set.of();
        }

        Set<String> keys = navigation.getKeys(false);
        keys.remove("enabled");
        return keys;
    }

    public static int getNavigationAbsoluteSlot(String navigationId) {
        ConfigurationSection section = getNavigationButtonSection(navigationId);

        if (section == null) {
            return -1;
        }

        int rowRelativeSlot = section.getInt("slot", -1);

        if (rowRelativeSlot < 0 || rowRelativeSlot > 8) {
            return -1;
        }

        return ((getClampedRows() - 1) * 9) + rowRelativeSlot;
    }
}