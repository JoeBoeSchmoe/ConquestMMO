package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.responseHandler.ComponentSerializerManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ✨	ActionBarResponseManager
 * Handles sending actionbar messages from structured response sections.
 */
public final class ActionBarResponseManager {

    private static final int DEFAULT_DURATION_TICKS = 60;
    private static final int DEFAULT_REFRESH_TICKS = 20;
    private static final int MAX_DURATION_TICKS = 600;

    private static final Map<UUID, BukkitTask> activeActionBars = new HashMap<>();

    private ActionBarResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Sends an actionbar to the player if defined in the message section.
     * <p>
     * Expected YAML:
     * actionbar: { text: "<gray>Example actionbar.", duration: 60 }
     * <p>
     * Optional YAML:
     * actionbar: { text: "<gray>Example actionbar.", duration: 60, refreshTicks: 20 }
     *
     * @param player       player to send to
     * @param section      message config section containing actionbar data
     * @param placeholders custom placeholders to apply
     */
    public static void send(Player player, ConfigurationSection section, Map<String, String> placeholders) {
        if (player == null || section == null) {
            return;
        }

        ConfigurationSection actionbarSection = section.getConfigurationSection("actionbar");

        if (actionbarSection == null) {
            return;
        }

        String raw = actionbarSection.getString("text", "");

        if (raw.isBlank()) {
            return;
        }

        try {
            clear(player);

            Component actionbarComponent = ComponentSerializerManager.format(player, raw, placeholders);

            int durationTicks = clampDuration(actionbarSection.getInt("duration", DEFAULT_DURATION_TICKS));
            int refreshTicks = Math.max(1, actionbarSection.getInt("refreshTicks", DEFAULT_REFRESH_TICKS));

            player.sendActionBar(actionbarComponent);

            if (durationTicks <= refreshTicks) {
                return;
            }

            UUID playerId = player.getUniqueId();

            BukkitTask task = new BukkitRunnable() {
                private int elapsedTicks = 0;

                @Override
                public void run() {
                    elapsedTicks += refreshTicks;

                    Player onlinePlayer = Bukkit.getPlayer(playerId);

                    if (onlinePlayer == null || !onlinePlayer.isOnline()) {
                        activeActionBars.remove(playerId);
                        cancel();
                        return;
                    }

                    if (elapsedTicks >= durationTicks) {
                        onlinePlayer.sendActionBar(Component.empty());
                        activeActionBars.remove(playerId);
                        cancel();
                        return;
                    }

                    onlinePlayer.sendActionBar(actionbarComponent);
                }
            }.runTaskTimer(ConquestMMO.getInstance(), refreshTicks, refreshTicks);

            activeActionBars.put(playerId, task);
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to send actionbar to player " + player.getName() + ".", e);
        }
    }

    /**
     * Clears one player's active actionbar task.
     */
    public static void clear(Player player) {
        if (player == null) {
            return;
        }

        BukkitTask task = activeActionBars.remove(player.getUniqueId());

        if (task != null) {
            task.cancel();
        }

        player.sendActionBar(Component.empty());
    }

    /**
     * Clears all active actionbar tasks.
     * Useful on plugin disable or hard reload.
     */
    public static void clearAll() {
        for (BukkitTask task : activeActionBars.values()) {
            if (task != null) {
                task.cancel();
            }
        }

        activeActionBars.clear();
    }

    private static int clampDuration(int durationTicks) {
        if (durationTicks <= 0) {
            return DEFAULT_DURATION_TICKS;
        }

        return Math.min(durationTicks, MAX_DURATION_TICKS);
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }
}