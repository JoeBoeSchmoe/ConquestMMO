package org.conquestPlugins.conquestMMO;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.conquestPlugins.conquestMMO.commandHandler.CommandManager;
import org.conquestPlugins.conquestMMO.configurationHandler.ConfigurationManager;
import org.conquestPlugins.conquestMMO.guiHandler.GUITimeoutManager;
import org.conquestPlugins.conquestMMO.guiHandler.OpenGUIManager;
import org.conquestPlugins.conquestMMO.guiHandler.guiListeners.GUIExampleListener;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities.GUIResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;

/**
 * ⚔️	ConquestMMO
 * Main plugin class.
 * <p>
 * Handles plugin lifecycle, configuration loading,
 * command registration, update notifications,
 * GUI access routing, GUI timeout handling,
 * reload routing, and shutdown cleanup.
 */
public final class ConquestMMO extends JavaPlugin {

    private static ConquestMMO instance;

    private ConfigurationManager configurationManager;
    private CommandManager commandManager;
    private OpenGUIManager openGUIManager;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        getLogger().info("🔧\tEnabling ConquestMMO...");

        initializeConfiguration();
        initializeGUIHandler();

        setupCommands();
        registerGUIListeners();

        // GUITimeoutManager.initialize();
        UpdateManager.initialize();

        // Future startup systems:
        // registerListeners();
        // initializePlayerData();
        // initializeAbilitySystems();

        getLogger().info("✅\tConquestMMO fully loaded.");
    }

    @Override
    public void onDisable() {
        getLogger().info("📦\tSaving ConquestMMO state...");

        /*
         * Future player data must be saved before configuration-backed
         * species and skill models are cleared.
         */
        // PlayerDataManager.saveAll();

        shutdownReloadableSystems();
        unregisterIntegrations();

        if (configurationManager != null) {
            configurationManager.clearRuntimeData();
        }

        commandManager = null;
        openGUIManager = null;
        configurationManager = null;

        // Future shutdown systems:
        // AbilityManager.clear();
        // PlayerDataManager.shutdown();
        // DatabaseManager.shutdown();

        instance = null;

        getLogger().info("🔻\tConquestMMO has been disabled.");
    }

    /**
     * Initializes all plugin configuration files and integrations.
     */
    private void initializeConfiguration() {
        configurationManager =
                new ConfigurationManager();

        configurationManager.initialize();
    }

    /**
     * Initializes the plugin GUI access manager.
     */
    private void initializeGUIHandler() {
        openGUIManager =
                new OpenGUIManager(this);
    }

    /**
     * Registers the root plugin command and tab completion.
     */
    private void setupCommands() {
        commandManager =
                new CommandManager();

        PluginCommand rootCommand =
                getCommand("conquestmmo");

        if (rootCommand == null) {
            getLogger().severe(
                    "❌\tFailed to register command: "
                            + "/conquestmmo is missing from plugin.yml."
            );

            return;
        }

        rootCommand.setExecutor(commandManager);
        rootCommand.setTabCompleter(commandManager);

        getLogger().info(
                "🧭\tRegistered command handler for /conquestmmo."
        );
    }

    /**
     * Registers GUI-related listeners.
     * <p>
     * Currently registers the example GUI listener while
     * the shared GUI framework is being transferred and tested.
     */
    private void registerGUIListeners() {
        getServer()
                .getPluginManager()
                .registerEvents(
                        new GUIExampleListener(),
                        this
                );

        getLogger().info(
                "🧩\tRegistered GUI listeners."
        );
    }

    /**
     * Reloads plugin configuration and all reloadable systems.
     * <p>
     * Runtime species and skill models are not manually cleared here.
     * ConfigurationManager replaces them after new configurations
     * have loaded successfully.
     */
    public void reload() {
        getLogger().info(
                "🔄\tReloading ConquestMMO..."
        );

        shutdownReloadableSystems();
        unregisterIntegrations();

        if (configurationManager == null) {
            configurationManager =
                    new ConfigurationManager();
        }

        configurationManager.initialize();

        initializeGUIHandler();
        setupCommands();

        // GUITimeoutManager.initialize();
        UpdateManager.initialize();

        // Future reload systems:
        // reloadAbilitySystems();
        // reloadPlayerSettings();

        getLogger().info(
                "✅\tConquestMMO reload complete."
        );
    }

    /**
     * Stops systems that support shutdown and reinitialization.
     */
    private void shutdownReloadableSystems() {
        UpdateManager.shutdown();
        GUITimeoutManager.shutdown();

        MessageResponseManager.cleanup();
        GUIResponseManager.clearAll();
    }

    /**
     * Unregisters active plugin integrations.
     */
    private void unregisterIntegrations() {
        if (configurationManager == null) {
            return;
        }

        configurationManager.unregisterIntegrations();
    }

    /**
     * Returns the active ConquestMMO plugin instance.
     *
     * @return active plugin instance
     */
    public static ConquestMMO getInstance() {
        return instance;
    }

    /**
     * Returns the plugin configuration manager.
     *
     * @return configuration manager
     */
    public ConfigurationManager getConfigurationManager() {
        return configurationManager;
    }

    /**
     * Returns the root command manager.
     *
     * @return command manager
     */
    public CommandManager getCommandManager() {
        return commandManager;
    }

    /**
     * Returns the GUI access manager.
     *
     * @return GUI manager
     */
    public OpenGUIManager getOpenGUIManager() {
        return openGUIManager;
    }
}