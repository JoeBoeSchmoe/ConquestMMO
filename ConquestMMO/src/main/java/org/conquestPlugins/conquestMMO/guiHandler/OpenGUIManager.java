package org.conquestPlugins.conquestMMO.guiHandler;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;

import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuManagers.GUIExampleManager;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.MenuHolderModel;

import java.util.UUID;
import java.util.logging.Logger;

/**
 * 🧩	OpenGUIManager
 * Central access point for opening plugin GUI menus.
 * <p>
 * Used by:
 * - Commands
 * - Interactions
 * - Listeners
 * - Future GUI flow managers
 * <p>
 * This class routes GUI open requests to the correct menu manager.
 */
public class OpenGUIManager {

    private final ConquestMMO plugin;

    private final GUIExampleManager guiExampleManager;

    public OpenGUIManager() {
        this(ConquestMMO.getInstance());
    }

    public OpenGUIManager(ConquestMMO plugin) {
        if (plugin == null) {
            throw new IllegalStateException("ConquestMMO instance is not available.");
        }

        this.plugin = plugin;
        Logger log = plugin.getLogger();

        this.guiExampleManager = new GUIExampleManager(log);
    }

    /**
     * Opens the example GUI menu for a player.
     *
     * @param player The player opening the menu.
     */
    public void openExampleMenu(Player player) {
        if (!canOpen(player)) {
            return;
        }

        guiExampleManager.open(player);
    }

    /**
     * Opens the example GUI menu for an online player by UUID.
     *
     * @param playerId The target player's UUID.
     */
    public void openExampleMenu(UUID playerId) {
        Player player = getOnlinePlayer(playerId);

        if (player == null) {
            return;
        }

        openExampleMenu(player);
    }

    /**
     * Closes the player's current plugin GUI, if one is open.
     *
     * @param player The player whose menu should close.
     */
    public void closeCurrentMenu(Player player) {
        if (player == null) {
            return;
        }

        if (!isViewingPluginMenu(player)) {
            return;
        }

        player.closeInventory();
    }

    /**
     * Checks whether the player is currently viewing any ConquestMMO GUI.
     *
     * @param player The player being checked.
     * @return true if the player is viewing a plugin GUI.
     */
    public boolean isViewingPluginMenu(Player player) {
        return getOpenMenuHolder(player) != null;
    }

    /**
     * Checks whether the player is currently viewing a specific menu.
     *
     * @param player The player being checked.
     * @param menuId The target menu id.
     * @return true if the player is viewing the requested menu.
     */
    public boolean isViewingMenu(Player player, String menuId) {
        if (menuId == null || menuId.isBlank()) {
            return false;
        }

        MenuHolderModel holder = getOpenMenuHolder(player);

        if (holder == null) {
            return false;
        }

        return menuId.equalsIgnoreCase(holder.getMenuId());
    }

    /**
     * Gets the currently open plugin GUI holder from a player.
     *
     * @param player The player being checked.
     * @return The open MenuHolderModel, or null if no plugin GUI is open.
     */
    public MenuHolderModel getOpenMenuHolder(Player player) {
        if (player == null) {
            return null;
        }

        InventoryView openInventory = player.getOpenInventory();

        Inventory topInventory = openInventory.getTopInventory();

        InventoryHolder holder = topInventory.getHolder();

        if (!(holder instanceof MenuHolderModel menuHolder)) {
            return null;
        }

        return menuHolder;
    }

    /**
     * Gets the example GUI manager.
     *
     * @return The example GUI manager.
     */
    public GUIExampleManager getGuiExampleManager() {
        return guiExampleManager;
    }

    /**
     * Gets the plugin instance.
     *
     * @return ConquestMMO instance.
     */
    public ConquestMMO getPlugin() {
        return plugin;
    }

    private boolean canOpen(Player player) {
        if (player == null) {
            return false;
        }

        if (!player.isOnline()) {
            return false;
        }

        return !player.isDead();
    }

    private Player getOnlinePlayer(UUID playerId) {
        if (playerId == null) {
            return null;
        }

        return Bukkit.getPlayer(playerId);
    }
}