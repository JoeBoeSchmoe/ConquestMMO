package org.conquestPlugins.conquestMMO.configurationHandler;

import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.AdminMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.GeneralMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.UserMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.integrationFiles.PlaceHolderAPIManager;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.AbstractSpeciesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.AtlantianFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.DwarfFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.ElfFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.HumanFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.OrcFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.VampireFile;
import org.conquestPlugins.conquestMMO.speciesHandler.SpeciesManager;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧩	ConfigurationManager
 * Handles configuration, species, and integration lifecycle.
 * <p>
 * Each configuration file class is responsible for:
 * - Loading itself
 * - Validating itself
 * - Exposing its own configuration data
 * <p>
 * Species configuration files additionally create immutable
 * species models that are registered in memory through SpeciesManager.
 */
public final class ConfigurationManager {

    private final Logger log;

    private final List<AbstractSpeciesFile> speciesFiles;

    /**
     * Creates the configuration manager and initializes all
     * supported species configuration loaders.
     */
    public ConfigurationManager() {
        ConquestMMO plugin = ConquestMMO.getInstance();

        if (plugin == null) {
            throw new IllegalStateException(
                    "ConquestMMO instance is not available yet."
            );
        }

        this.log = plugin.getLogger();

        this.speciesFiles = List.of(
                new HumanFile(),
                new ElfFile(),
                new DwarfFile(),
                new OrcFile(),
                new VampireFile(),
                new AtlantianFile()
        );
    }

    /**
     * Initializes or reloads all configuration files, species models,
     * and supported integrations.
     * <p>
     * Safe to call from:
     * - onEnable()
     * - Plugin reload logic
     */
    public void initialize() {
        try {
            log.info("📦\tLoading configuration files...");

            loadCoreConfigurations();
            loadMessageConfigurations();
            loadSpeciesConfigurations();

            // GUI files are optional.
            // Loaded while testing and perfecting the base GUI handler.
            // GUIExampleFile.load();

            setupIntegrations();

            log.info("✅\tConfiguration loading complete.");
        } catch (Exception exception) {
            log.log(
                    Level.SEVERE,
                    "❌\tFailed to load configuration files.",
                    exception
            );
        }
    }

    /**
     * Reloads all configuration files, species models,
     * and supported integrations.
     */
    public void reload() {
        initialize();
    }

    /**
     * Loads the plugin's core configuration files.
     */
    private void loadCoreConfigurations() {
        ConfigFile.load();
    }

    /**
     * Loads all message configuration files.
     */
    private void loadMessageConfigurations() {
        GeneralMessagesFile.load();
        UserMessagesFile.load();
        AdminMessagesFile.load();
    }

    /**
     * Loads all species configuration files, creates their models,
     * and replaces the active in-memory species registry.
     * <p>
     * Every new model is created before the existing registry is cleared.
     * This prevents a failed reload from leaving SpeciesManager partially
     * populated with a mixture of old and new models.
     */
    private void loadSpeciesConfigurations() {
        log.info("🧬\tLoading species configurations...");

        for (AbstractSpeciesFile speciesFile : speciesFiles) {
            speciesFile.load();
        }

        List<SpeciesModel> loadedModels = speciesFiles.stream()
                .map(AbstractSpeciesFile::createModel)
                .toList();

        SpeciesManager.clear();

        for (SpeciesModel speciesModel : loadedModels) {
            SpeciesManager.registerSpecies(speciesModel);

            log.info(
                    getSpeciesEmoji(speciesModel)
                            + "\tRegistered "
                            + formatSpeciesName(speciesModel)
                            + " species model."
            );
        }

        if (!SpeciesManager.areAllSpeciesLoaded()) {
            throw new IllegalStateException(
                    "Expected "
                            + speciesFiles.size()
                            + " species models, but registered "
                            + SpeciesManager.getLoadedSpeciesCount()
                            + "."
            );
        }

        log.info(
                "✅\tLoaded "
                        + SpeciesManager.getLoadedSpeciesCount()
                        + " species model(s)."
        );
    }

    /**
     * Gets the log emoji associated with a species.
     *
     * @param speciesModel loaded species model
     * @return species log emoji
     */
    private String getSpeciesEmoji(SpeciesModel speciesModel) {
        return switch (speciesModel.getSpeciesType()) {
            case HUMAN -> "🧑";
            case ELF -> "🧝";
            case DWARF -> "⛏️";
            case ORC -> "🪓";
            case VAMPIRE -> "🧛";
            case ATLANTIAN -> "🌊";
        };
    }

    /**
     * Formats a species enum value for readable logging.
     *
     * @param speciesModel loaded species model
     * @return formatted species name
     */
    private String formatSpeciesName(SpeciesModel speciesModel) {
        String name = speciesModel
                .getSpeciesType()
                .name()
                .toLowerCase();

        return Character.toUpperCase(name.charAt(0))
                + name.substring(1);
    }

    /**
     * Initializes all supported external integrations.
     */
    private void setupIntegrations() {
        setupPlaceholderAPI();

        // Future integrations:
        // setupVault();
    }

    /**
     * Unregisters and shuts down all supported external integrations.
     * <p>
     * Called from the plugin's onDisable().
     */
    public void unregisterIntegrations() {
        log.info("🔌\tUnregistering integrations...");

        PlaceHolderAPIManager.unregister();

        // Future integrations:
        // VaultManager.shutdown();

        log.info("✅\tIntegrations unregistered.");
    }

    /**
     * Clears all loaded runtime configuration data.
     * <p>
     * Intended to be called during plugin shutdown.
     */
    public void clearRuntimeData() {
        log.info("🧹\tClearing loaded species models...");

        SpeciesManager.clear();

        log.info("✅\tSpecies models cleared.");
    }

    /**
     * Initializes PlaceholderAPI integration if enabled.
     */
    private void setupPlaceholderAPI() {
        boolean enabled = ConfigFile.isPlaceholderAPIEnabled();

        PlaceHolderAPIManager.initialize(enabled);
    }

    /**
     * Future Vault integration setup.
     */

    /*
    private void setupVault() {
        boolean enabled = ConfigFile.isVaultEnabled();
        VaultManager.initialize(enabled);
    }
    */
}