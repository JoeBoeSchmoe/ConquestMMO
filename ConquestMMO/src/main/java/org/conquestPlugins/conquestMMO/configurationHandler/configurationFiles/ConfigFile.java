package org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles;

import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.skillsHandler.SkillType;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.EnumSet;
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

    private static final String FILE_NAME = "config.yml";

    private static final String SPECIES_PATH =
            "species";

    private static final String AVAILABLE_SPECIES_PATH =
            SPECIES_PATH + ".available";

    private static final String SKILLS_PATH =
            "skills";

    private static final String AVAILABLE_SKILLS_PATH =
            SKILLS_PATH + ".available";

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
            File dataFolder =
                    plugin.getDataFolder();

            if (!dataFolder.exists()
                    && !dataFolder.mkdirs()) {

                throw new IllegalStateException(
                        "Failed to create plugin data folder: "
                                + dataFolder.getAbsolutePath()
                );
            }

            file = new File(
                    dataFolder,
                    FILE_NAME
            );

            if (!file.exists()) {
                createDefaultFile(
                        plugin,
                        log
                );
            }

            YamlConfiguration loadedConfig =
                    new YamlConfiguration();

            loadedConfig.load(file);

            config = loadedConfig;

            log.info(
                    "✅\tLoaded "
                            + FILE_NAME
                            + " successfully."
            );

            checkAll();
        } catch (Exception exception) {
            config = null;

            log.log(
                    Level.SEVERE,
                    "❌\tFailed to load "
                            + FILE_NAME
                            + ".",
                    exception
            );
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
        Logger log =
                plugin().getLogger();

        log.info(
                "🔍\tValidating "
                        + FILE_NAME
                        + " structure..."
        );

        checkGeneralSettings();
        checkSpeciesSettings();
        checkSkillSettings();
        checkIntegrationSettings();
        checkGuiSettings();
    }

    /**
     * Validates required general configuration keys.
     */
    private static void checkGeneralSettings() {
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
    }

    /**
     * Validates required species configuration keys.
     */
    private static void checkSpeciesSettings() {
        check(SPECIES_PATH);
        check(SPECIES_PATH + ".enabled");
        check(AVAILABLE_SPECIES_PATH);

        for (SpeciesType speciesType :
                SpeciesType.values()) {

            check(
                    AVAILABLE_SPECIES_PATH
                            + "."
                            + toConfigKey(speciesType)
            );
        }
    }

    /**
     * Validates required skill configuration keys.
     */
    private static void checkSkillSettings() {
        check(SKILLS_PATH);
        check(SKILLS_PATH + ".enabled");
        check(AVAILABLE_SKILLS_PATH);

        for (SkillType skillType :
                SkillType.values()) {

            check(
                    AVAILABLE_SKILLS_PATH
                            + "."
                            + toConfigKey(skillType)
            );
        }
    }

    /**
     * Validates required integration configuration keys.
     */
    private static void checkIntegrationSettings() {
        check("integrations.placeholderapi.enabled");
        check("integrations.vault.enabled");
    }

    /**
     * Validates required GUI configuration keys.
     */
    private static void checkGuiSettings() {
        check("gui.idle-timeout.enabled");
        check("gui.idle-timeout.timeout-seconds");
        check("gui.idle-timeout.check-interval-seconds");
    }

    /**
     * Warns when a required config.yml key is missing.
     *
     * @param path configuration path
     */
    private static void check(String path) {
        if (!contains(path)) {
            plugin().getLogger().warning(
                    "⚠️\tMissing "
                            + FILE_NAME
                            + " key: '"
                            + path
                            + "'."
            );
        }
    }

    /**
     * Gets the loaded configuration.
     *
     * @return loaded config.yml
     */
    public static YamlConfiguration getConfig() {
        return config;
    }

    /**
     * Gets the physical config.yml file.
     *
     * @return configuration file
     */
    public static File getFile() {
        return file;
    }

    /**
     * Checks whether a configuration path exists.
     *
     * @param path configuration path
     * @return true when the path exists
     */
    public static boolean contains(String path) {
        return config != null
                && config.contains(path);
    }

    public static String getString(String path) {
        return config != null
                ? config.getString(path)
                : null;
    }

    public static String getString(
            String path,
            String defaultValue
    ) {
        return config != null
                ? config.getString(
                path,
                defaultValue
        )
                : defaultValue;
    }

    public static boolean getBoolean(
            String path,
            boolean defaultValue
    ) {
        if (config == null) {
            return defaultValue;
        }

        Object rawValue =
                config.get(path);

        if (!(rawValue instanceof Boolean booleanValue)) {
            return defaultValue;
        }

        return booleanValue;
    }

    public static int getInt(
            String path,
            int defaultValue
    ) {
        if (config == null) {
            return defaultValue;
        }

        Object rawValue =
                config.get(path);

        if (!(rawValue instanceof Number numberValue)) {
            return defaultValue;
        }

        return numberValue.intValue();
    }

    public static long getLong(
            String path,
            long defaultValue
    ) {
        if (config == null) {
            return defaultValue;
        }

        Object rawValue =
                config.get(path);

        if (!(rawValue instanceof Number numberValue)) {
            return defaultValue;
        }

        return numberValue.longValue();
    }

    public static double getDouble(
            String path,
            double defaultValue
    ) {
        if (config == null) {
            return defaultValue;
        }

        Object rawValue =
                config.get(path);

        if (!(rawValue instanceof Number numberValue)) {
            return defaultValue;
        }

        return numberValue.doubleValue();
    }

    public static List<String> getStringList(
            String path
    ) {
        return config != null
                ? config.getStringList(path)
                : List.of();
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
        return getBoolean(
                "general.world-restrictions.enabled",
                false
        );
    }

    public static Set<String> getAllowedWorlds() {
        Set<String> worlds =
                new LinkedHashSet<>();

        for (String worldName :
                getStringList(
                        "general.world-restrictions.allowed-worlds"
                )) {

            if (worldName == null
                    || worldName.isBlank()) {

                continue;
            }

            worlds.add(
                    normalizeWorldName(worldName)
            );
        }

        return Set.copyOf(worlds);
    }

    public static List<String> getCommandAliases() {
        return List.copyOf(
                getStringList(
                        "general.command-aliases"
                )
        );
    }

    // ---------------------------------------------------------------------
    // Cooldown Settings
    // ---------------------------------------------------------------------

    public static long getCommandCooldownMs() {
        return Math.max(
                0L,
                getLong(
                        "general.cooldowns.command-delay-ms",
                        500L
                )
        );
    }

    public static long getGuiCooldownMs() {
        return Math.max(
                0L,
                getLong(
                        "general.cooldowns.gui-delay-ms",
                        250L
                )
        );
    }

    public static long getInteractionCooldownMs() {
        return Math.max(
                0L,
                getLong(
                        "general.cooldowns.interaction-delay-ms",
                        250L
                )
        );
    }

    // ---------------------------------------------------------------------
    // Species Settings
    // ---------------------------------------------------------------------

    /**
     * Checks whether the complete species system is enabled.
     *
     * @return true when species gameplay is enabled
     */
    public static boolean isSpeciesSystemEnabled() {
        return getBoolean(
                SPECIES_PATH + ".enabled",
                true
        );
    }

    /**
     * Checks whether a specific species is enabled.
     * <p>
     * When the species system is disabled, this returns false.
     * If the species system is enabled but every species is disabled,
     * Human is treated as enabled.
     *
     * @param speciesType species being checked
     * @return true when the species is available
     */
    public static boolean isSpeciesEnabled(
            SpeciesType speciesType
    ) {
        if (speciesType == null
                || !isSpeciesSystemEnabled()) {

            return false;
        }

        Set<SpeciesType> explicitlyEnabled =
                getExplicitlyEnabledSpecies();

        if (explicitlyEnabled.isEmpty()) {
            return speciesType
                    == SpeciesType.HUMAN;
        }

        return explicitlyEnabled.contains(
                speciesType
        );
    }

    /**
     * Gets all enabled species.
     * <p>
     * Human is returned as the fallback when the species system is
     * enabled but every individual species is disabled.
     *
     * @return immutable enabled-species set
     */
    public static Set<SpeciesType> getEnabledSpecies() {
        if (!isSpeciesSystemEnabled()) {
            return Set.of();
        }

        EnumSet<SpeciesType> enabledSpecies =
                getExplicitlyEnabledSpecies();

        if (enabledSpecies.isEmpty()) {
            plugin().getLogger().warning(
                    "⚠️\tSpecies system is enabled, but every species "
                            + "is disabled. Using HUMAN as the fallback species."
            );

            return Set.of(
                    SpeciesType.HUMAN
            );
        }

        return Set.copyOf(
                enabledSpecies
        );
    }

    /**
     * Gets species explicitly enabled in config.yml.
     * <p>
     * This does not apply the Human fallback.
     *
     * @return explicitly enabled species
     */
    private static EnumSet<SpeciesType>
    getExplicitlyEnabledSpecies() {
        EnumSet<SpeciesType> enabledSpecies =
                EnumSet.noneOf(
                        SpeciesType.class
                );

        for (SpeciesType speciesType :
                SpeciesType.values()) {

            if (getBoolean(
                    AVAILABLE_SPECIES_PATH
                            + "."
                            + toConfigKey(speciesType),
                    false
            )) {
                enabledSpecies.add(
                        speciesType
                );
            }
        }

        return enabledSpecies;
    }

    public static boolean isHumanEnabled() {
        return isSpeciesEnabled(
                SpeciesType.HUMAN
        );
    }

    public static boolean isDwarfEnabled() {
        return isSpeciesEnabled(
                SpeciesType.DWARF
        );
    }

    public static boolean isElfEnabled() {
        return isSpeciesEnabled(
                SpeciesType.ELF
        );
    }

    public static boolean isOrcEnabled() {
        return isSpeciesEnabled(
                SpeciesType.ORC
        );
    }

    public static boolean isVampireEnabled() {
        return isSpeciesEnabled(
                SpeciesType.VAMPIRE
        );
    }

    public static boolean isAtlantianEnabled() {
        return isSpeciesEnabled(
                SpeciesType.ATLANTIAN
        );
    }

    // ---------------------------------------------------------------------
    // Skill Settings
    // ---------------------------------------------------------------------

    /**
     * Checks whether the complete skill system is enabled.
     *
     * @return true when skills are enabled
     */
    public static boolean isSkillSystemEnabled() {
        return getBoolean(
                SKILLS_PATH + ".enabled",
                true
        );
    }

    /**
     * Checks whether an individual skill is enabled.
     * <p>
     * Skills do not use a forced fallback.
     *
     * @param skillType skill being checked
     * @return true when the skill system and skill are enabled
     */
    public static boolean isSkillEnabled(
            SkillType skillType
    ) {
        if (skillType == null
                || !isSkillSystemEnabled()) {

            return false;
        }

        return getBoolean(
                AVAILABLE_SKILLS_PATH
                        + "."
                        + toConfigKey(skillType),
                false
        );
    }

    /**
     * Gets every enabled skill.
     * <p>
     * Unlike species, no skill is automatically enabled when
     * every configured skill is disabled.
     *
     * @return immutable enabled-skill set
     */
    public static Set<SkillType> getEnabledSkills() {
        if (!isSkillSystemEnabled()) {
            return Set.of();
        }

        EnumSet<SkillType> enabledSkills =
                EnumSet.noneOf(
                        SkillType.class
                );

        for (SkillType skillType :
                SkillType.values()) {

            if (isSkillEnabled(skillType)) {
                enabledSkills.add(
                        skillType
                );
            }
        }

        if (enabledSkills.isEmpty()) {
            plugin().getLogger().warning(
                    "⚠️\tSkill system is enabled, but every "
                            + "individual skill is disabled."
            );

            return Set.of();
        }

        return Set.copyOf(
                enabledSkills
        );
    }

    public static boolean isAgilityEnabled() {
        return isSkillEnabled(
                SkillType.AGILITY
        );
    }

    public static boolean isCookingEnabled() {
        return isSkillEnabled(
                SkillType.COOKING
        );
    }

    public static boolean isDurabilityEnabled() {
        return isSkillEnabled(
                SkillType.DURABILITY
        );
    }

    public static boolean isForgingEnabled() {
        return isSkillEnabled(
                SkillType.FORGING
        );
    }

    public static boolean isMagicEnabled() {
        return isSkillEnabled(
                SkillType.MAGIC
        );
    }

    public static boolean isMiningEnabled() {
        return isSkillEnabled(
                SkillType.MINING
        );
    }

    public static boolean isSpeedEnabled() {
        return isSkillEnabled(
                SkillType.SPEED
        );
    }

    public static boolean isStaminaEnabled() {
        return isSkillEnabled(
                SkillType.STAMINA
        );
    }

    public static boolean isStrengthEnabled() {
        return isSkillEnabled(
                SkillType.STRENGTH
        );
    }

    public static boolean isSwimmingEnabled() {
        return isSkillEnabled(
                SkillType.SWIMMING
        );
    }

    public static boolean isSwordsmanshipEnabled() {
        return isSkillEnabled(
                SkillType.SWORDSMANSHIP
        );
    }

    public static boolean isWoodcuttingEnabled() {
        return isSkillEnabled(
                SkillType.WOODCUTTING
        );
    }

    // ---------------------------------------------------------------------
    // GUI Settings
    // ---------------------------------------------------------------------

    public static boolean isGuiIdleTimeoutEnabled() {
        return getBoolean(
                "gui.idle-timeout.enabled",
                true
        );
    }

    /**
     * Gets the configured GUI idle timeout.
     * <p>
     * Returns zero when idle timeout is disabled.
     *
     * @return timeout in seconds
     */
    public static int getGuiIdleTimeoutSeconds() {
        if (!isGuiIdleTimeoutEnabled()) {
            return 0;
        }

        return Math.max(
                0,
                getInt(
                        "gui.idle-timeout.timeout-seconds",
                        60
                )
        );
    }

    /**
     * Gets how often the GUI timeout task checks open menus.
     *
     * @return check interval in seconds
     */
    public static int getGuiIdleTimeoutCheckIntervalSeconds() {
        return Math.max(
                1,
                getInt(
                        "gui.idle-timeout.check-interval-seconds",
                        5
                )
        );
    }

    /**
     * Gets the GUI idle timeout in server ticks.
     *
     * @return timeout in ticks
     */
    public static long getGuiIdleTimeoutTicks() {
        return getGuiIdleTimeoutSeconds()
                * 20L;
    }

    /**
     * Gets the GUI timeout check interval in server ticks.
     *
     * @return check interval in ticks
     */
    public static long getGuiIdleTimeoutCheckIntervalTicks() {
        return getGuiIdleTimeoutCheckIntervalSeconds()
                * 20L;
    }

    // ---------------------------------------------------------------------
    // Update Notification Settings
    // ---------------------------------------------------------------------

    public static boolean isUpdateNotifyEnabled() {
        return getBoolean(
                "general.notify-update.enabled",
                false
        );
    }

    public static boolean isUpdateNotifyOnJoin() {
        return getBoolean(
                "general.notify-update.notify-on-join",
                true
        );
    }

    public static long getUpdateCheckIntervalMinutes() {
        return Math.max(
                1L,
                getLong(
                        "general.notify-update.check-interval-minutes",
                        60L
                )
        );
    }

    public static String getUpdateVersionUrl() {
        return getString(
                "general.notify-update.version-url",
                ""
        ).trim();
    }

    public static String getUpdateDownloadUrl() {
        return getString(
                "general.notify-update.download-url",
                ""
        ).trim();
    }

    // ---------------------------------------------------------------------
    // Integration Settings
    // ---------------------------------------------------------------------

    public static boolean isPlaceholderAPIEnabled() {
        return getBoolean(
                "integrations.placeholderapi.enabled",
                true
        );
    }

    public static boolean isVaultEnabled() {
        return getBoolean(
                "integrations.vault.enabled",
                true
        );
    }

    // ---------------------------------------------------------------------
    // World Restriction Utility
    // ---------------------------------------------------------------------

    public static boolean isWorldAllowed(
            World world
    ) {
        if (world == null) {
            return false;
        }

        return isWorldAllowed(
                world.getName()
        );
    }

    public static boolean isWorldAllowed(
            String worldName
    ) {
        if (!isWorldRestrictionsEnabled()) {
            return true;
        }

        if (worldName == null
                || worldName.isBlank()) {

            return false;
        }

        return getAllowedWorlds().contains(
                normalizeWorldName(worldName)
        );
    }

    /**
     * Converts a species type into its YAML key.
     */
    private static String toConfigKey(
            SpeciesType speciesType
    ) {
        return speciesType
                .name()
                .toLowerCase(Locale.ROOT)
                .replace('_', '-');
    }

    /**
     * Converts a skill type into its YAML key.
     */
    private static String toConfigKey(
            SkillType skillType
    ) {
        return skillType
                .name()
                .toLowerCase(Locale.ROOT)
                .replace('_', '-');
    }

    private static String normalizeWorldName(
            String worldName
    ) {
        return worldName
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Copies the embedded config.yml resource into the plugin folder.
     */
    private static void createDefaultFile(
            ConquestMMO plugin,
            Logger log
    ) throws Exception {
        try (
                InputStream inputStream =
                        plugin.getResource(FILE_NAME)
        ) {
            if (inputStream == null) {
                throw new IllegalStateException(
                        "Missing embedded "
                                + FILE_NAME
                                + " resource in plugin jar."
                );
            }

            Files.copy(
                    inputStream,
                    file.toPath()
            );

            log.info(
                    "📄\tCreated default "
                            + FILE_NAME
            );
        }
    }

    /**
     * Gets the active plugin instance.
     *
     * @return ConquestMMO plugin instance
     */
    private static ConquestMMO plugin() {
        ConquestMMO plugin =
                ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException(
                    "ConquestMMO instance is not available yet."
            );
        }

        return plugin;
    }
}