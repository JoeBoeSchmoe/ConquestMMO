package org.conquestPlugins.conquestMMO.configurationHandler.skillFiles;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.skillsHandler.SkillType;
import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.AgilityMilestones;
import org.conquestPlugins.conquestMMO.skillsHandler.skillModels.AgilitySkill;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🏃	AgilitySkillFile
 * Loads and validates SkillsConfiguration/Agility.yml.
 * <p>
 * The configuration defines:
 * - Whether Agility is enabled
 * - Minimum and maximum Agility levels
 * - Milestone progression ranges
 * - Explicit movement and fall-damage rewards
 * <p>
 * Milestone ranges are used to validate progression structure.
 * The explicit entries under skill.milestones are used to build
 * the runtime AgilityMilestones model.
 */
public final class AgilitySkillFile {

    private static final String DIRECTORY_NAME =
            "SkillsConfiguration";

    private static final String FILE_NAME =
            "Agility.yml";

    private static final String RESOURCE_PATH =
            DIRECTORY_NAME + "/" + FILE_NAME;

    private static final String SKILL_TYPE_PATH =
            "skill.type";

    private static final String ENABLED_PATH =
            "skill.enabled";

    private static final String MINIMUM_LEVEL_PATH =
            "skill.levels.minimum-level";

    private static final String MAXIMUM_LEVEL_PATH =
            "skill.levels.maximum-level";

    private static final String MILESTONE_RANGES_PATH =
            "skill.milestone-ranges";

    private static final String MILESTONES_PATH =
            "skill.milestones";

    private YamlConfiguration configuration;
    private File file;

    private AgilityMilestones agilityMilestones;

    private boolean enabled;

    /**
     * Loads, validates, and builds the Agility configuration.
     * <p>
     * Existing loaded data is only replaced after the new file has
     * been completely validated and converted into an
     * AgilityMilestones model.
     *
     * @return true when the file was loaded successfully
     */
    public synchronized boolean load() {
        ConquestMMO plugin = plugin();
        Logger log = plugin.getLogger();

        try {
            File loadedFile =
                    prepareConfigurationFile(plugin);

            YamlConfiguration loadedConfiguration =
                    loadStrictly(loadedFile);

            validateSkillType(loadedConfiguration);

            boolean loadedEnabled =
                    readRequiredBoolean(
                            loadedConfiguration,
                            ENABLED_PATH
                    );

            int minimumLevel =
                    readRequiredInteger(
                            loadedConfiguration,
                            MINIMUM_LEVEL_PATH
                    );

            int maximumLevel =
                    readRequiredInteger(
                            loadedConfiguration,
                            MAXIMUM_LEVEL_PATH
                    );

            validateLevelBounds(
                    minimumLevel,
                    maximumLevel
            );

            Set<Integer> generatedMilestones =
                    readMilestoneRanges(
                            loadedConfiguration,
                            minimumLevel,
                            maximumLevel
                    );

            LoadedMilestones loadedMilestones =
                    readMilestoneRewards(
                            loadedConfiguration,
                            minimumLevel,
                            maximumLevel
                    );

            validateMilestoneAgreement(
                    generatedMilestones,
                    loadedMilestones.levels()
            );

            AgilityMilestones loadedAgilityMilestones =
                    loadedMilestones.builder().build();

            this.file = loadedFile;
            this.configuration = loadedConfiguration;
            this.enabled = loadedEnabled;
            this.agilityMilestones =
                    loadedAgilityMilestones;

            log.info(
                    "✅\tLoaded "
                            + FILE_NAME
                            + " with "
                            + loadedAgilityMilestones
                            .getMilestones()
                            .size()
                            + " milestone(s)."
            );

            return true;
        } catch (Exception exception) {
            log.log(
                    Level.SEVERE,
                    "❌\tFailed to load " + RESOURCE_PATH + ".",
                    exception
            );

            return false;
        }
    }

    /**
     * Reloads Agility.yml.
     *
     * @return true when the reload succeeded
     */
    public boolean reload() {
        return load();
    }

    /**
     * Checks whether Agility.yml has been loaded successfully.
     *
     * @return true when configuration and milestones are available
     */
    public boolean isLoaded() {
        return configuration != null
                && file != null
                && agilityMilestones != null;
    }

    /**
     * Checks whether the Agility skill is enabled.
     *
     * @return configured enabled state
     */
    public boolean isEnabled() {
        requireLoaded();

        return enabled;
    }

    /**
     * Gets the loaded Agility milestone model.
     *
     * @return configured Agility milestones
     */
    public AgilityMilestones getAgilityMilestones() {
        requireLoaded();

        return agilityMilestones;
    }

    /**
     * Gets the loaded YAML configuration.
     *
     * @return Agility configuration
     */
    public YamlConfiguration getConfiguration() {
        requireLoaded();

        return configuration;
    }

    /**
     * Gets the physical Agility.yml file.
     *
     * @return Agility configuration file
     */
    public File getFile() {
        requireLoaded();

        return file;
    }

    /**
     * Creates a new Agility skill at its configured minimum level.
     *
     * @return new Agility skill
     */
    public AgilitySkill createSkill() {
        return new AgilitySkill(
                getAgilityMilestones()
        );
    }

    /**
     * Creates a new Agility skill at a supplied saved level.
     *
     * @param level saved player Agility level
     * @return new Agility skill
     */
    public AgilitySkill createSkill(int level) {
        return new AgilitySkill(
                getAgilityMilestones(),
                level
        );
    }

    /**
     * Reads every configured milestone range and generates the
     * expected milestone levels.
     */
    private static Set<Integer> readMilestoneRanges(
            YamlConfiguration configuration,
            int minimumLevel,
            int maximumLevel
    ) {
        ConfigurationSection rangesSection =
                configuration.getConfigurationSection(
                        MILESTONE_RANGES_PATH
                );

        if (rangesSection == null) {
            throw new IllegalArgumentException(
                    "Missing required configuration section: "
                            + MILESTONE_RANGES_PATH
                            + "."
            );
        }

        if (rangesSection.getKeys(false).isEmpty()) {
            throw new IllegalArgumentException(
                    MILESTONE_RANGES_PATH
                            + " cannot be empty."
            );
        }

        List<String> rangeNames =
                new ArrayList<>(
                        rangesSection.getKeys(false)
                );

        Collections.sort(rangeNames);

        Set<Integer> generatedMilestones =
                new TreeSet<>();

        for (String rangeName : rangeNames) {
            String rangePath =
                    MILESTONE_RANGES_PATH
                            + "."
                            + rangeName;

            ConfigurationSection rangeSection =
                    rangesSection.getConfigurationSection(
                            rangeName
                    );

            if (rangeSection == null) {
                throw new IllegalArgumentException(
                        rangePath
                                + " must be a configuration section."
                );
            }

            int start =
                    readRequiredInteger(
                            rangeSection,
                            "start",
                            rangePath + ".start"
                    );

            int end =
                    readRequiredInteger(
                            rangeSection,
                            "end",
                            rangePath + ".end"
                    );

            int interval =
                    readRequiredInteger(
                            rangeSection,
                            "interval",
                            rangePath + ".interval"
                    );

            MilestoneRange milestoneRange =
                    new MilestoneRange(
                            rangeName,
                            start,
                            end,
                            interval
                    );

            milestoneRange.validate(
                    minimumLevel,
                    maximumLevel
            );

            for (int milestone :
                    milestoneRange.generateMilestones()) {

                if (!generatedMilestones.add(milestone)) {
                    throw new IllegalArgumentException(
                            "Milestone "
                                    + milestone
                                    + " is generated by multiple "
                                    + "milestone ranges."
                    );
                }
            }
        }

        return Set.copyOf(generatedMilestones);
    }

    /**
     * Reads every explicit Agility milestone reward and adds it
     * to the AgilityMilestones builder.
     */
    private static LoadedMilestones readMilestoneRewards(
            YamlConfiguration configuration,
            int minimumLevel,
            int maximumLevel
    ) {
        ConfigurationSection milestonesSection =
                configuration.getConfigurationSection(
                        MILESTONES_PATH
                );

        if (milestonesSection == null) {
            throw new IllegalArgumentException(
                    "Missing required configuration section: "
                            + MILESTONES_PATH
                            + "."
            );
        }

        if (milestonesSection.getKeys(false).isEmpty()) {
            throw new IllegalArgumentException(
                    MILESTONES_PATH
                            + " cannot be empty."
            );
        }

        TreeMap<Integer, ConfigurationSection> orderedRewards =
                new TreeMap<>();

        for (String milestoneKey :
                milestonesSection.getKeys(false)) {

            int milestoneLevel =
                    parseMilestoneLevel(milestoneKey);

            ConfigurationSection rewardSection =
                    milestonesSection
                            .getConfigurationSection(
                                    milestoneKey
                            );

            if (rewardSection == null) {
                throw new IllegalArgumentException(
                        MILESTONES_PATH
                                + "."
                                + milestoneKey
                                + " must be a configuration section."
                );
            }

            orderedRewards.put(
                    milestoneLevel,
                    rewardSection
            );
        }

        AgilityMilestones.Builder builder =
                AgilityMilestones.builder(
                        minimumLevel,
                        maximumLevel
                );

        Set<Integer> loadedLevels =
                new TreeSet<>();

        for (
                var rewardEntry :
                orderedRewards.entrySet()
        ) {
            int milestoneLevel =
                    rewardEntry.getKey();

            ConfigurationSection rewardSection =
                    rewardEntry.getValue();

            String milestonePath =
                    MILESTONES_PATH
                            + "."
                            + milestoneLevel;

            double movementIncreasePercent =
                    readRequiredDouble(
                            rewardSection,
                            "movement-increase-percent",
                            milestonePath
                                    + ".movement-increase-percent"
                    );

            double fallDamageReductionPercent =
                    readRequiredDouble(
                            rewardSection,
                            "fall-damage-reduction-percent",
                            milestonePath
                                    + ".fall-damage-reduction-percent"
                    );

            builder.addMilestone(
                    milestoneLevel,
                    movementIncreasePercent,
                    fallDamageReductionPercent
            );

            loadedLevels.add(milestoneLevel);
        }

        return new LoadedMilestones(
                builder,
                Set.copyOf(loadedLevels)
        );
    }

    /**
     * Ensures generated range milestones and explicit reward
     * milestones describe the exact same progression.
     */
    private static void validateMilestoneAgreement(
            Set<Integer> generatedMilestones,
            Set<Integer> rewardMilestones
    ) {
        Set<Integer> missingRewards =
                new TreeSet<>(generatedMilestones);

        missingRewards.removeAll(rewardMilestones);

        Set<Integer> unexpectedRewards =
                new TreeSet<>(rewardMilestones);

        unexpectedRewards.removeAll(generatedMilestones);

        if (!missingRewards.isEmpty()
                || !unexpectedRewards.isEmpty()) {

            throw new IllegalArgumentException(
                    "Milestone ranges and rewards do not match. "
                            + "Missing rewards: "
                            + missingRewards
                            + "; rewards outside configured ranges: "
                            + unexpectedRewards
                            + "."
            );
        }
    }

    /**
     * Validates that this file represents the Agility skill.
     */
    private static void validateSkillType(
            YamlConfiguration configuration
    ) {
        String configuredType =
                readRequiredString(
                        configuration,
                        SKILL_TYPE_PATH
                );

        if (!SkillType.AGILITY.name()
                .equalsIgnoreCase(
                        configuredType.trim()
                )) {

            throw new IllegalArgumentException(
                    SKILL_TYPE_PATH
                            + " must be "
                            + SkillType.AGILITY.name()
                            + ", but was "
                            + configuredType
                            + "."
            );
        }
    }

    /**
     * Validates configured skill level bounds.
     */
    private static void validateLevelBounds(
            int minimumLevel,
            int maximumLevel
    ) {
        if (minimumLevel < 0) {
            throw new IllegalArgumentException(
                    MINIMUM_LEVEL_PATH
                            + " cannot be negative."
            );
        }

        if (maximumLevel <= minimumLevel) {
            throw new IllegalArgumentException(
                    MAXIMUM_LEVEL_PATH
                            + " must be greater than "
                            + MINIMUM_LEVEL_PATH
                            + "."
            );
        }
    }

    /**
     * Converts a YAML milestone key into its numeric level.
     */
    private static int parseMilestoneLevel(
            String milestoneKey
    ) {
        try {
            return Integer.parseInt(
                    milestoneKey
            );
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    MILESTONES_PATH
                            + " contains a nonnumeric milestone key: "
                            + milestoneKey
                            + ".",
                    exception
            );
        }
    }

    /**
     * Creates the SkillsConfiguration folder and copies the
     * embedded Agility.yml resource when needed.
     */
    private static File prepareConfigurationFile(
            ConquestMMO plugin
    ) throws IOException {
        File directory =
                new File(
                        plugin.getDataFolder(),
                        DIRECTORY_NAME
                );

        if (!directory.exists()
                && !directory.mkdirs()) {

            throw new IOException(
                    "Failed to create directory: "
                            + directory.getAbsolutePath()
            );
        }

        File targetFile =
                new File(
                        directory,
                        FILE_NAME
                );

        if (targetFile.exists()) {
            return targetFile;
        }

        try (
                InputStream inputStream =
                        plugin.getResource(
                                RESOURCE_PATH
                        )
        ) {
            if (inputStream == null) {
                throw new IOException(
                        "Missing embedded resource: "
                                + RESOURCE_PATH
                );
            }

            Files.copy(
                    inputStream,
                    targetFile.toPath()
            );
        }

        plugin.getLogger().info(
                "📄\tCreated default " + RESOURCE_PATH
        );

        return targetFile;
    }

    /**
     * Loads YAML strictly so malformed YAML throws an exception
     * instead of silently producing an empty configuration.
     */
    private static YamlConfiguration loadStrictly(
            File file
    ) throws Exception {
        YamlConfiguration configuration =
                new YamlConfiguration();

        configuration.load(file);

        return configuration;
    }

    /**
     * Reads a required string from a configuration.
     */
    private static String readRequiredString(
            YamlConfiguration configuration,
            String path
    ) {
        Object value =
                configuration.get(path);

        if (!(value instanceof String stringValue)
                || stringValue.isBlank()) {

            throw new IllegalArgumentException(
                    path
                            + " must be a nonblank string."
            );
        }

        return stringValue;
    }

    /**
     * Reads a required boolean from a configuration.
     */
    private static boolean readRequiredBoolean(
            YamlConfiguration configuration,
            String path
    ) {
        Object value =
                configuration.get(path);

        if (!(value instanceof Boolean booleanValue)) {
            throw new IllegalArgumentException(
                    path + " must be true or false."
            );
        }

        return booleanValue;
    }

    /**
     * Reads a required integer from a configuration.
     */
    private static int readRequiredInteger(
            YamlConfiguration configuration,
            String path
    ) {
        Object value =
                configuration.get(path);

        if (!(value instanceof Number numberValue)) {
            throw new IllegalArgumentException(
                    path + " must be an integer."
            );
        }

        double doubleValue =
                numberValue.doubleValue();

        int integerValue =
                numberValue.intValue();

        if (!Double.isFinite(doubleValue)
                || doubleValue != integerValue) {

            throw new IllegalArgumentException(
                    path + " must be a whole integer."
            );
        }

        return integerValue;
    }

    /**
     * Reads a required integer from a configuration section.
     */
    private static int readRequiredInteger(
            ConfigurationSection section,
            String key,
            String fullPath
    ) {
        Object value =
                section.get(key);

        if (!(value instanceof Number numberValue)) {
            throw new IllegalArgumentException(
                    fullPath + " must be an integer."
            );
        }

        double doubleValue =
                numberValue.doubleValue();

        int integerValue =
                numberValue.intValue();

        if (!Double.isFinite(doubleValue)
                || doubleValue != integerValue) {

            throw new IllegalArgumentException(
                    fullPath
                            + " must be a whole integer."
            );
        }

        return integerValue;
    }

    /**
     * Reads a required numeric value from a configuration section.
     */
    private static double readRequiredDouble(
            ConfigurationSection section,
            String key,
            String fullPath
    ) {
        Object value =
                section.get(key);

        if (!(value instanceof Number numberValue)) {
            throw new IllegalArgumentException(
                    fullPath
                            + " must be a numeric value."
            );
        }

        double doubleValue =
                numberValue.doubleValue();

        if (!Double.isFinite(doubleValue)) {
            throw new IllegalArgumentException(
                    fullPath
                            + " must be finite."
            );
        }

        return doubleValue;
    }

    /**
     * Ensures this file has completed at least one successful load.
     */
    private void requireLoaded() {
        if (!isLoaded()) {
            throw new IllegalStateException(
                    FILE_NAME
                            + " has not been loaded successfully."
            );
        }
    }

    /**
     * Gets the active ConquestMMO plugin instance.
     */
    private static ConquestMMO plugin() {
        ConquestMMO plugin =
                ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException(
                    "ConquestMMO instance is not available."
            );
        }

        return plugin;
    }

    /**
     * Stores the milestone builder and explicit loaded levels.
     */
    private record LoadedMilestones(
            AgilityMilestones.Builder builder,
            Set<Integer> levels
    ) {
    }

    /**
     * Stores one named milestone progression range.
     */
    private static final class MilestoneRange {

        private final String name;
        private final int start;
        private final int end;
        private final int interval;

        private MilestoneRange(
                String name,
                int start,
                int end,
                int interval
        ) {
            this.name = name;
            this.start = start;
            this.end = end;
            this.interval = interval;
        }

        /**
         * Validates this milestone range.
         */
        private void validate(
                int minimumLevel,
                int maximumLevel
        ) {
            if (start <= minimumLevel) {
                throw new IllegalArgumentException(
                        "Milestone range '"
                                + name
                                + "' must start above level "
                                + minimumLevel
                                + "."
                );
            }

            if (end < start) {
                throw new IllegalArgumentException(
                        "Milestone range '"
                                + name
                                + "' cannot end before it starts."
                );
            }

            if (end > maximumLevel) {
                throw new IllegalArgumentException(
                        "Milestone range '"
                                + name
                                + "' cannot exceed maximum level "
                                + maximumLevel
                                + "."
                );
            }

            if (interval <= 0) {
                throw new IllegalArgumentException(
                        "Milestone range '"
                                + name
                                + "' interval must be greater than 0."
                );
            }

            if ((end - start) % interval != 0) {
                throw new IllegalArgumentException(
                        "Milestone range '"
                                + name
                                + "' does not land exactly on its "
                                + "configured end level."
                );
            }
        }

        /**
         * Generates the milestone levels represented by this range.
         */
        private List<Integer> generateMilestones() {
            List<Integer> milestones =
                    new ArrayList<>();

            for (
                    long level = start;
                    level <= end;
                    level += interval
            ) {
                milestones.add(
                        Math.toIntExact(level)
                );
            }

            return List.copyOf(milestones);
        }
    }
}