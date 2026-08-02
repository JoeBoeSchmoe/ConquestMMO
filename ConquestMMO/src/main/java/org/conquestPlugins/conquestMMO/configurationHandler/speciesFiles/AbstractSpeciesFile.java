package org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles;

import org.bukkit.configuration.file.YamlConfiguration;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.AttributeValidator;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧬	AbstractSpeciesFile
 * Base configuration loader for species files stored within
 * SpeciesConfiguration.
 * <p>
 * Handles:
 * - Creating missing species configuration files
 * - Loading YAML configuration values
 * - Validating required attributes and traits
 * - Validating the configured species type
 * - Providing safe fallback values
 * - Creating the corresponding in-memory species model
 * <p>
 * Concrete species file classes only need to provide:
 * - File name
 * - Expected species type
 * - Default trait values
 * - Species model construction
 */
public abstract class AbstractSpeciesFile {

    protected static final String DIRECTORY_NAME = "SpeciesConfiguration";

    protected static final String SPECIES_PATH = "species";
    protected static final String ATTRIBUTES_PATH =
            SPECIES_PATH + ".attributes";
    protected static final String TRAITS_PATH =
            SPECIES_PATH + ".traits";

    protected static final double DEFAULT_MULTIPLIER = 1.0D;

    private static final String[] ATTRIBUTE_KEYS = {
            "mining",
            "woodcutting",
            "speed",
            "strength",
            "swimming",
            "stamina",
            "durability",
            "agility",
            "mana-affinity",
            "forging",
            "cooking"
    };

    private static final String[] TRAIT_KEYS = {
            "can-be-in-sun",
            "aqua-breathing",
            "water-mining"
    };

    private final String fileName;
    private final String resourcePath;
    private final SpeciesType expectedSpeciesType;

    private final boolean defaultCanBeInSun;
    private final boolean defaultAquaBreathing;
    private final boolean defaultWaterMining;

    private YamlConfiguration config;
    private File file;

    /**
     * Creates a species configuration loader.
     *
     * @param fileName species configuration file name
     * @param expectedSpeciesType species type expected inside the file
     * @param defaultCanBeInSun fallback sunlight trait
     * @param defaultAquaBreathing fallback underwater breathing trait
     * @param defaultWaterMining fallback underwater mining trait
     */
    protected AbstractSpeciesFile(
            String fileName,
            SpeciesType expectedSpeciesType,
            boolean defaultCanBeInSun,
            boolean defaultAquaBreathing,
            boolean defaultWaterMining
    ) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException(
                    "fileName cannot be null or blank."
            );
        }

        if (expectedSpeciesType == null) {
            throw new IllegalArgumentException(
                    "expectedSpeciesType cannot be null."
            );
        }

        this.fileName = fileName;
        this.resourcePath =
                DIRECTORY_NAME + "/" + fileName;
        this.expectedSpeciesType = expectedSpeciesType;

        this.defaultCanBeInSun = defaultCanBeInSun;
        this.defaultAquaBreathing = defaultAquaBreathing;
        this.defaultWaterMining = defaultWaterMining;
    }

    /**
     * Loads or creates this species configuration file.
     */
    public final void load() {
        ConquestMMO plugin = plugin();
        Logger log = plugin.getLogger();

        try {
            File dataFolder = plugin.getDataFolder();

            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                throw new IllegalStateException(
                        "Failed to create plugin data folder: "
                                + dataFolder.getAbsolutePath()
                );
            }

            File speciesDirectory = new File(
                    dataFolder,
                    DIRECTORY_NAME
            );

            if (!speciesDirectory.exists()
                    && !speciesDirectory.mkdirs()) {

                throw new IllegalStateException(
                        "Failed to create species directory: "
                                + speciesDirectory.getAbsolutePath()
                );
            }

            file = new File(
                    speciesDirectory,
                    fileName
            );

            if (!file.exists()) {
                createDefaultFile(
                        plugin,
                        log
                );
            }

            config = YamlConfiguration.loadConfiguration(file);

            log.info(
                    "✅\tLoaded " + fileName + " successfully."
            );

            checkAll();
        } catch (Exception exception) {
            config = null;

            log.log(
                    Level.SEVERE,
                    "❌\tFailed to load " + fileName + ".",
                    exception
            );
        }
    }

    /**
     * Reloads this species configuration file from disk.
     */
    public final void reload() {
        load();
    }

    /**
     * Creates the in-memory species model from the loaded configuration.
     *
     * @return configured species model
     */
    public final SpeciesModel createModel() {
        requireLoaded();

        SpeciesType configuredSpeciesType =
                getConfiguredSpeciesType();

        if (configuredSpeciesType != expectedSpeciesType) {
            throw new IllegalStateException(
                    fileName
                            + " must declare species.type as "
                            + expectedSpeciesType
                            + ", but found "
                            + configuredSpeciesType
                            + "."
            );
        }

        return createSpeciesModel(
                getMultiplier("mining"),
                getMultiplier("woodcutting"),
                getMultiplier("speed"),
                getMultiplier("strength"),
                getMultiplier("swimming"),
                getMultiplier("stamina"),
                getMultiplier("durability"),
                getMultiplier("agility"),
                getMultiplier("mana-affinity"),
                getMultiplier("forging"),
                getMultiplier("cooking"),
                getTrait(
                        "can-be-in-sun",
                        defaultCanBeInSun
                ),
                getTrait(
                        "aqua-breathing",
                        defaultAquaBreathing
                ),
                getTrait(
                        "water-mining",
                        defaultWaterMining
                )
        );
    }

    /**
     * Creates the concrete species model.
     *
     * @param miningMultiplier Mining multiplier
     * @param woodcuttingMultiplier Woodcutting multiplier
     * @param speedMultiplier Speed multiplier
     * @param strengthMultiplier Strength multiplier
     * @param swimmingMultiplier Swimming multiplier
     * @param staminaMultiplier Stamina multiplier
     * @param durabilityMultiplier Durability multiplier
     * @param agilityMultiplier Agility multiplier
     * @param manaAffinityMultiplier Mana Affinity multiplier
     * @param forgingMultiplier Forging multiplier
     * @param cookingMultiplier Cooking multiplier
     * @param canBeInSun sunlight trait
     * @param aquaBreathing underwater breathing trait
     * @param waterMining underwater mining trait
     * @return concrete species model
     */
    protected abstract SpeciesModel createSpeciesModel(
            double miningMultiplier,
            double woodcuttingMultiplier,
            double speedMultiplier,
            double strengthMultiplier,
            double swimmingMultiplier,
            double staminaMultiplier,
            double durabilityMultiplier,
            double agilityMultiplier,
            double manaAffinityMultiplier,
            double forgingMultiplier,
            double cookingMultiplier,
            boolean canBeInSun,
            boolean aquaBreathing,
            boolean waterMining
    );

    /**
     * Validates every required species configuration key.
     */
    private void checkAll() {
        Logger log = plugin().getLogger();

        log.info(
                "🔍\tValidating " + fileName + " structure..."
        );

        check(SPECIES_PATH);
        check(SPECIES_PATH + ".type");

        check(ATTRIBUTES_PATH);

        for (String attributeKey : ATTRIBUTE_KEYS) {
            checkAttribute(attributeKey);
            validateMultiplier(attributeKey);
        }

        check(TRAITS_PATH);

        for (String traitKey : TRAIT_KEYS) {
            checkTrait(traitKey);
            validateTrait(traitKey);
        }

        validateSpeciesType();
    }

    /**
     * Validates the species type declared inside the YAML file.
     */
    private void validateSpeciesType() {
        String configuredType = config.getString(
                SPECIES_PATH + ".type",
                ""
        );

        if (configuredType == null || configuredType.isBlank()) {
            return;
        }

        try {
            SpeciesType speciesType = SpeciesType.valueOf(
                    configuredType
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );

            if (speciesType != expectedSpeciesType) {
                plugin().getLogger().warning(
                        "⚠️\t"
                                + fileName
                                + " species.type should be "
                                + expectedSpeciesType
                                + ", but found "
                                + speciesType
                                + "."
                );
            }
        } catch (IllegalArgumentException exception) {
            plugin().getLogger().warning(
                    "⚠️\tInvalid "
                            + fileName
                            + " species type: '"
                            + configuredType
                            + "'."
            );
        }
    }

    /**
     * Warns when a required attribute key is missing.
     *
     * @param key attribute key
     */
    private void checkAttribute(String key) {
        check(ATTRIBUTES_PATH + "." + key);
    }

    /**
     * Warns when a required trait key is missing.
     *
     * @param key trait key
     */
    private void checkTrait(String key) {
        check(TRAITS_PATH + "." + key);
    }

    /**
     * Warns when a required YAML path is missing.
     *
     * @param path full YAML path
     */
    private void check(String path) {
        if (!containsRaw(path)) {
            plugin().getLogger().warning(
                    "⚠️\tMissing "
                            + fileName
                            + " key: '"
                            + path
                            + "'."
            );
        }
    }

    /**
     * Validates one configured multiplier.
     *
     * @param key attribute key
     */
    private void validateMultiplier(String key) {
        String path = ATTRIBUTES_PATH + "." + key;

        if (!containsRaw(path)) {
            return;
        }

        Object rawValue = config.get(path);

        if (!(rawValue instanceof Number number)) {
            plugin().getLogger().warning(
                    "⚠️\t"
                            + fileName
                            + " key '"
                            + path
                            + "' must be numeric."
            );

            return;
        }

        try {
            AttributeValidator.validateMultiplier(
                    number.doubleValue(),
                    toFieldName(key)
            );
        } catch (IllegalArgumentException exception) {
            plugin().getLogger().warning(
                    "⚠️\tInvalid "
                            + fileName
                            + " value at '"
                            + path
                            + "': "
                            + exception.getMessage()
            );
        }
    }

    /**
     * Validates one configured trait.
     *
     * @param key trait key
     */
    private void validateTrait(String key) {
        String path = TRAITS_PATH + "." + key;

        if (!containsRaw(path)) {
            return;
        }

        Object rawValue = config.get(path);

        if (!(rawValue instanceof Boolean)) {
            plugin().getLogger().warning(
                    "⚠️\t"
                            + fileName
                            + " key '"
                            + path
                            + "' must be true or false."
            );
        }
    }

    /**
     * Gets the species type declared inside this configuration.
     *
     * @return configured species type
     */
    public final SpeciesType getConfiguredSpeciesType() {
        requireLoaded();

        String configuredType = config.getString(
                SPECIES_PATH + ".type",
                expectedSpeciesType.name()
        );

        if (configuredType == null || configuredType.isBlank()) {
            return expectedSpeciesType;
        }

        try {
            return SpeciesType.valueOf(
                    configuredType
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            plugin().getLogger().warning(
                    "⚠️\tInvalid "
                            + fileName
                            + " species type '"
                            + configuredType
                            + "'. Using "
                            + expectedSpeciesType
                            + "."
            );

            return expectedSpeciesType;
        }
    }

    /**
     * Gets a validated species multiplier.
     *
     * @param key attribute key
     * @return validated multiplier or {@code 1.0}
     */
    public final double getMultiplier(String key) {
        requireLoaded();

        String path = ATTRIBUTES_PATH + "." + key;
        Object rawValue = config.get(path);

        if (!(rawValue instanceof Number number)) {
            warnFallback(
                    path,
                    DEFAULT_MULTIPLIER
            );

            return DEFAULT_MULTIPLIER;
        }

        try {
            return AttributeValidator.validateMultiplier(
                    number.doubleValue(),
                    toFieldName(key)
            );
        } catch (IllegalArgumentException exception) {
            warnFallback(
                    path,
                    DEFAULT_MULTIPLIER
            );

            return DEFAULT_MULTIPLIER;
        }
    }

    /**
     * Gets a configured species trait.
     *
     * @param key trait key
     * @param defaultValue fallback value
     * @return configured trait value
     */
    public final boolean getTrait(
            String key,
            boolean defaultValue
    ) {
        requireLoaded();

        String path = TRAITS_PATH + "." + key;
        Object rawValue = config.get(path);

        if (rawValue == null) {
            return defaultValue;
        }

        if (!(rawValue instanceof Boolean booleanValue)) {
            warnFallback(
                    path,
                    defaultValue
            );

            return defaultValue;
        }

        return booleanValue;
    }

    /**
     * Gets the loaded YAML configuration.
     *
     * @return loaded configuration
     */
    public final YamlConfiguration getConfig() {
        return config;
    }

    /**
     * Gets the species configuration file.
     *
     * @return configuration file
     */
    public final File getFile() {
        return file;
    }

    /**
     * Gets the expected species type.
     *
     * @return expected species type
     */
    public final SpeciesType getExpectedSpeciesType() {
        return expectedSpeciesType;
    }

    /**
     * Gets the species configuration file name.
     *
     * @return file name
     */
    public final String getFileName() {
        return fileName;
    }

    /**
     * Checks whether the configuration has been loaded.
     *
     * @return true when configuration data is available
     */
    public final boolean isLoaded() {
        return config != null;
    }

    /**
     * Checks whether a raw YAML path exists.
     *
     * @param path full YAML path
     * @return true when the path exists
     */
    public final boolean containsRaw(String path) {
        return config != null
                && config.contains(path);
    }

    /**
     * Copies the embedded species resource into the plugin directory.
     */
    private void createDefaultFile(
            ConquestMMO plugin,
            Logger log
    ) throws Exception {
        try (InputStream inputStream =
                     plugin.getResource(resourcePath)) {

            if (inputStream == null) {
                throw new IllegalStateException(
                        "Missing embedded resource: "
                                + resourcePath
                );
            }

            Files.copy(
                    inputStream,
                    file.toPath()
            );

            log.info(
                    "📄\tCreated default " + fileName
            );
        }
    }

    /**
     * Logs that an invalid configuration value is being replaced
     * with its fallback value.
     */
    private void warnFallback(
            String path,
            Object fallbackValue
    ) {
        plugin().getLogger().warning(
                "⚠️\tInvalid or missing "
                        + fileName
                        + " value at '"
                        + path
                        + "'. Using "
                        + fallbackValue
                        + "."
        );
    }

    /**
     * Converts a YAML attribute key into a readable Java field name.
     *
     * @param key YAML attribute key
     * @return field name used by validation messages
     */
    private String toFieldName(String key) {
        String[] parts = key.split("-");
        StringBuilder fieldName = new StringBuilder(parts[0]);

        for (int index = 1; index < parts.length; index++) {
            if (parts[index].isEmpty()) {
                continue;
            }

            fieldName.append(
                    Character.toUpperCase(
                            parts[index].charAt(0)
                    )
            );

            fieldName.append(
                    parts[index].substring(1)
            );
        }

        fieldName.append("Multiplier");

        return fieldName.toString();
    }

    /**
     * Ensures this configuration has been loaded.
     */
    private void requireLoaded() {
        if (config == null) {
            throw new IllegalStateException(
                    fileName + " has not been loaded yet."
            );
        }
    }

    /**
     * Gets the active plugin instance.
     *
     * @return ConquestMMO plugin instance
     */
    private static ConquestMMO plugin() {
        ConquestMMO plugin = ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException(
                    "ConquestMMO instance is not available yet."
            );
        }

        return plugin;
    }
}