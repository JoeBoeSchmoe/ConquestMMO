package org.conquestPlugins.conquestMMO.configurationHandler;

import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.AdminMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.GeneralMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.UserMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.integrationFiles.PlaceHolderAPIManager;
import org.conquestPlugins.conquestMMO.configurationHandler.skillFiles.AgilitySkillFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.AbstractSpeciesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.AtlantianFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.DwarfFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.ElfFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.HumanFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.OrcFile;
import org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles.VampireFile;
import org.conquestPlugins.conquestMMO.skillsHandler.SkillType;
import org.conquestPlugins.conquestMMO.skillsHandler.SkillsManager;
import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.AgilityMilestones;
import org.conquestPlugins.conquestMMO.speciesHandler.SpeciesManager;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧩	ConfigurationManager
 * Handles configuration, species, skills, and integration lifecycle.
 * <p>
 * Configuration files are loaded and validated before their
 * resulting runtime models are registered in memory.
 */
public final class ConfigurationManager {

    private final Logger log;

    private final List<AbstractSpeciesFile> speciesFiles;

    private final AgilitySkillFile agilitySkillFile;

    /**
     * Creates the configuration manager and supported configuration loaders.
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

        this.agilitySkillFile =
                new AgilitySkillFile();
    }

    /**
     * Initializes or reloads all configuration files and runtime models.
     */
    public void initialize() {
        try {
            log.info("📦\tLoading configuration files...");

            loadCoreConfigurations();
            loadMessageConfigurations();
            loadSpeciesConfigurations();
            loadSkillConfigurations();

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
     * Reloads all configuration systems.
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
     * Loads enabled species configuration files and replaces
     * the active species registry.
     */
    private void loadSpeciesConfigurations() {
        log.info("🧬\tLoading species configurations...");

        if (!ConfigFile.isSpeciesSystemEnabled()) {
            SpeciesManager.clear();

            log.info(
                    "⏸️\tSpecies system is disabled. "
                            + "No species models were loaded."
            );

            return;
        }

        Set<SpeciesType> enabledSpecies =
                ConfigFile.getEnabledSpecies();

        List<AbstractSpeciesFile> enabledSpeciesFiles =
                speciesFiles.stream()
                        .filter(speciesFile ->
                                enabledSpecies.contains(
                                        speciesFile.getExpectedSpeciesType()
                                )
                        )
                        .toList();

        validateEnabledSpeciesFiles(
                enabledSpecies,
                enabledSpeciesFiles
        );

        for (AbstractSpeciesFile speciesFile :
                enabledSpeciesFiles) {

            speciesFile.load();
        }

        List<SpeciesModel> loadedModels =
                enabledSpeciesFiles.stream()
                        .map(AbstractSpeciesFile::createModel)
                        .toList();

        SpeciesManager.clear();

        for (SpeciesModel speciesModel : loadedModels) {
            SpeciesManager.registerSpecies(speciesModel);

            log.info(
                    getSpeciesEmoji(
                            speciesModel.getSpeciesType()
                    )
                            + "\tRegistered "
                            + formatEnumName(
                            speciesModel.getSpeciesType().name()
                    )
                            + " species model."
            );
        }

        validateRegisteredSpecies(enabledSpecies);

        log.info(
                "✅\tLoaded "
                        + SpeciesManager.getLoadedSpeciesCount()
                        + " enabled species model(s)."
        );
    }

    /**
     * Loads only enabled and currently implemented skill files.
     * <p>
     * Skill configurations are built before the current registry
     * is cleared, preventing failed reloads from erasing valid data.
     */
    private void loadSkillConfigurations() {
        log.info("📚\tLoading skill configurations...");

        if (!ConfigFile.isSkillSystemEnabled()) {
            SkillsManager.clear();

            log.info(
                    "⏸️\tSkill system is disabled. "
                            + "No skill configurations were loaded."
            );

            return;
        }

        Set<SkillType> enabledSkills =
                ConfigFile.getEnabledSkills();

        if (enabledSkills.isEmpty()) {
            SkillsManager.clear();

            log.warning(
                    "⚠️\tNo individual skills are enabled."
            );

            return;
        }

        AgilityMilestones loadedAgilityMilestones =
                null;

        /*
         * Only Agility currently has a completed skill file loader.
         * Additional skill loaders will be added here as they are built.
         */
        if (enabledSkills.contains(SkillType.AGILITY)) {
            if (!agilitySkillFile.load()) {
                throw new IllegalStateException(
                        "Failed to load enabled skill: AGILITY."
                );
            }

            if (!agilitySkillFile.isEnabled()) {
                log.warning(
                        "⚠️\tAgility is enabled in config.yml, but "
                                + "skill.enabled is false in Agility.yml. "
                                + "Agility will not be registered."
                );
            } else {
                loadedAgilityMilestones =
                        agilitySkillFile.getAgilityMilestones();
            }
        }

        /*
         * Replace the active skill registry only after every implemented
         * enabled skill file has loaded successfully.
         */
        SkillsManager.clear();

        if (loadedAgilityMilestones != null) {
            SkillsManager.registerSkill(
                    SkillType.AGILITY,
                    loadedAgilityMilestones
            );

            log.info(
                    "🏃\tRegistered Agility skill configuration."
            );
        }

        logUnimplementedEnabledSkills(enabledSkills);

        log.info(
                "✅\tLoaded "
                        + SkillsManager.getLoadedSkillCount()
                        + " implemented skill configuration(s)."
        );
    }

    /**
     * Logs enabled skills that do not yet have configuration loaders.
     *
     * @param enabledSkills enabled skills from config.yml
     */
    private void logUnimplementedEnabledSkills(
            Set<SkillType> enabledSkills
    ) {
        for (SkillType skillType : enabledSkills) {
            if (skillType == SkillType.AGILITY) {
                continue;
            }

            log.info(
                    "⏭️\tSkipped "
                            + formatEnumName(skillType.name())
                            + ": skill loader is not implemented yet."
            );
        }
    }

    /**
     * Verifies every enabled species has a file loader.
     */
    private void validateEnabledSpeciesFiles(
            Set<SpeciesType> enabledSpecies,
            List<AbstractSpeciesFile> enabledFiles
    ) {
        if (enabledFiles.size() != enabledSpecies.size()) {
            throw new IllegalStateException(
                    "Expected "
                            + enabledSpecies.size()
                            + " enabled species file loader(s), but found "
                            + enabledFiles.size()
                            + "."
            );
        }

        for (SpeciesType speciesType : enabledSpecies) {
            boolean hasLoader =
                    enabledFiles.stream()
                            .anyMatch(speciesFile ->
                                    speciesFile.getExpectedSpeciesType()
                                            == speciesType
                            );

            if (!hasLoader) {
                throw new IllegalStateException(
                        "No species configuration loader exists for "
                                + speciesType
                                + "."
                );
            }
        }
    }

    /**
     * Verifies the species registry matches enabled species.
     */
    private void validateRegisteredSpecies(
            Set<SpeciesType> enabledSpecies
    ) {
        if (SpeciesManager.getLoadedSpeciesCount()
                != enabledSpecies.size()) {

            throw new IllegalStateException(
                    "Expected "
                            + enabledSpecies.size()
                            + " enabled species model(s), but registered "
                            + SpeciesManager.getLoadedSpeciesCount()
                            + "."
            );
        }

        for (SpeciesType speciesType : enabledSpecies) {
            if (!SpeciesManager.isLoaded(speciesType)) {
                throw new IllegalStateException(
                        "Enabled species "
                                + speciesType
                                + " was not registered."
                );
            }
        }
    }

    /**
     * Gets the log emoji associated with a species.
     */
    private String getSpeciesEmoji(
            SpeciesType speciesType
    ) {
        return switch (speciesType) {
            case HUMAN -> "🧑";
            case ELF -> "🧝";
            case DWARF -> "⛏️";
            case ORC -> "🪓";
            case VAMPIRE -> "🧛";
            case ATLANTIAN -> "🌊";
        };
    }

    /**
     * Formats an enum constant into a readable name.
     */
    private String formatEnumName(String enumName) {
        String[] words =
                enumName
                        .toLowerCase(Locale.ROOT)
                        .split("_");

        StringBuilder formattedName =
                new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }

            if (!formattedName.isEmpty()) {
                formattedName.append(' ');
            }

            formattedName.append(
                    Character.toUpperCase(word.charAt(0))
            );

            formattedName.append(
                    word.substring(1)
            );
        }

        return formattedName.toString();
    }

    /**
     * Initializes supported external integrations.
     */
    private void setupIntegrations() {
        setupPlaceholderAPI();

        // Future integrations:
        // setupVault();
    }

    /**
     * Unregisters supported integrations.
     */
    public void unregisterIntegrations() {
        log.info("🔌\tUnregistering integrations...");

        PlaceHolderAPIManager.unregister();

        log.info("✅\tIntegrations unregistered.");
    }

    /**
     * Clears runtime registries during plugin shutdown.
     */
    public void clearRuntimeData() {
        log.info("🧹\tClearing runtime models...");

        SpeciesManager.clear();
        SkillsManager.clear();

        log.info(
                "✅\tSpecies and skill models cleared."
        );
    }

    /**
     * Initializes PlaceholderAPI when enabled.
     */
    private void setupPlaceholderAPI() {
        boolean enabled =
                ConfigFile.isPlaceholderAPIEnabled();

        PlaceHolderAPIManager.initialize(enabled);
    }
}