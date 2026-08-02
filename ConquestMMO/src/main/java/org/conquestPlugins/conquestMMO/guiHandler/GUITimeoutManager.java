package org.conquestPlugins.conquestMMO.guiHandler;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.MenuHolderModel;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🕒	GUITimeoutManager
 * Handles idle timeout closing for plugin GUI menus.
 * <p>
 * Responsibilities:
 * - Starts one repeating timeout check task
 * - Scans online players for open ConquestMMO GUI menus
 * - Closes menus that have exceeded their configured idle timeout
 * - Shuts down safely on reload/disable
 */
public final class GUITimeoutManager {

    private static BukkitTask timeoutTask;

    private GUITimeoutManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Starts the GUI idle timeout task.
     * <p>
     * Safe to call from onEnable().
     */
    public static void initialize() {
        shutdown();

        if (!ConfigFile.isGuiIdleTimeoutEnabled()) {
            log().info("🕒\tGUI idle timeout is disabled.");
            return;
        }

        int timeoutSeconds = ConfigFile.getGuiIdleTimeoutSeconds();

        if (timeoutSeconds <= 0) {
            log().info("🕒\tGUI idle timeout is disabled because timeout-seconds is 0.");
            return;
        }

        long checkIntervalTicks = ConfigFile.getGuiIdleTimeoutCheckIntervalTicks();

        timeoutTask = new BukkitRunnable() {
            @Override
            public void run() {
                checkOpenMenus();
            }
        }.runTaskTimer(
                ConquestMMO.getInstance(),
                checkIntervalTicks,
                checkIntervalTicks
        );

        log().info("🕒\tStarted GUI idle timeout task. Timeout: "
                + timeoutSeconds
                + "s, Check interval: "
                + ConfigFile.getGuiIdleTimeoutCheckIntervalSeconds()
                + "s.");
    }

    /**
     * Restarts the GUI idle timeout task.
     * <p>
     * Safe to call from plugin reload logic.
     */
    public static void restart() {
        shutdown();
        initialize();
    }

    /**
     * Stops the GUI idle timeout task.
     * <p>
     * Safe to call from reload and onDisable().
     */
    public static void shutdown() {
        if (timeoutTask == null) {
            return;
        }

        timeoutTask.cancel();
        timeoutTask = null;

        log().info("🕒\tStopped GUI idle timeout task.");
    }

    /**
     * Checks all online players for open plugin GUIs.
     */
    private static void checkOpenMenus() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayer(player);
        }
    }

    /**
     * Checks one player's currently open inventory.
     *
     * @param player The player being checked.
     */
    private static void checkPlayer(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        MenuHolderModel holder = getOpenMenuHolder(player);

        if (holder == null) {
            return;
        }

        try {
            if (!holder.isPlayer(player)) {
                player.closeInventory();
                return;
            }

            if (!holder.isIdleTimedOut()) {
                return;
            }

            holder.closeMenu();
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to process GUI timeout for player " + player.getName() + ".", e);
        }
    }

    /**
     * Gets the currently open plugin GUI holder from a player.
     *
     * @param player The player being checked.
     * @return The open MenuHolderModel, or null if no plugin GUI is open.
     */
    private static MenuHolderModel getOpenMenuHolder(Player player) {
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
     * Checks whether the timeout task is currently running.
     *
     * @return true if running.
     */
    public static boolean isRunning() {
        return timeoutTask != null && !timeoutTask.isCancelled();
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }
}