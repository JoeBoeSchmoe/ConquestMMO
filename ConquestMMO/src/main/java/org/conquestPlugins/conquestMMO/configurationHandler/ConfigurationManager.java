package org.conquestPlugins.conquestMMO.configurationHandler;

import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.AdminMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.GeneralMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.UserMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.integrationFiles.PlaceHolderAPIManager;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧩	ConfigurationManager
 * Handles configuration lifecycle and future integration startup.
 * <p>
 * Each configuration file class is responsible for:
 * - Loading itself
 * - Validating itself
 * - Exposing its own getters
 */
public class ConfigurationManager {

    private final Logger log;

    public ConfigurationManager() {
        ConquestMMO plugin = ConquestMMO.getInstance();
        this.log = plugin.getLogger();
    }

    /**
     * Initializes or reloads all configuration files and integrations.
     * <p>
     * Safe to call from:
     * - onEnable()
     * - plugin reload logic
     */
    public void initialize() {
        try {
            log.info("📦\tLoading configuration files...");

            ConfigFile.load();
            GeneralMessagesFile.load();
            UserMessagesFile.load();
            AdminMessagesFile.load();

            // GUI files are optional.
            // Loaded for now while testing and perfecting the base GUI handler.
            // GUIExampleFile.load();

            setupIntegrations();

            log.info("✅\tConfiguration loading complete.");
        } catch (Exception e) {
            log.log(Level.SEVERE, "❌\tFailed to load configuration files.", e);
        }
    }

    /**
     * Convenience reload method.
     */
    public void reload() {
        initialize();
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