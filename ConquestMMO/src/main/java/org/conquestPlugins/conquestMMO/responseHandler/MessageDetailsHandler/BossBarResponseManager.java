package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.responseHandler.ComponentSerializerManager;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🔩	BossBarResponseManager
 * Handles sending customizable, optionally animated bossbars to players safely.
 */
public final class BossBarResponseManager {

    private static final Map<UUID, BossBarEntry> activeBars = new HashMap<>();

    private record BossBarEntry(BossBar bar, BukkitTask animationTask, BukkitTask hideTask) {}

    private BossBarResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Sends a bossbar to the player if defined in the message section.
     * <p>
     * Expected YAML:
     * bossbar: { text: "<green>Example", color: "GREEN", overlay: "PROGRESS", time: 60, progress: 1.0, flags: [ ] }
     * <p>
     * Optional animation YAML:
     * bossbar:
     *   progressStart: 1.0
     *   progressEnd: 0.0
     *   animationTicks: 2
     * <p>
     * Optional flags:
     * flags: [ DARKEN_SCREEN, PLAY_BOSS_MUSIC, CREATE_WORLD_FOG ]
     *
     * @param player       player to send to
     * @param section      message config section containing bossbar data
     * @param placeholders custom placeholders to apply
     */
    public static void send(Player player, ConfigurationSection section, Map<String, String> placeholders) {
        if (player == null || section == null) {
            return;
        }

        ConfigurationSection bossbarSection = section.getConfigurationSection("bossbar");

        if (bossbarSection == null) {
            return;
        }

        try {
            String rawText = bossbarSection.getString("text", "").trim();

            if (rawText.isEmpty()) {
                return;
            }

            UUID playerId = player.getUniqueId();

            clear(player);

            String colorRaw = bossbarSection.getString("color", "WHITE");
            String overlayRaw = bossbarSection.getString("overlay", "PROGRESS");

            long timeTicks = Math.max(1L, bossbarSection.getLong("time", 60L));
            int animationRate = Math.max(1, bossbarSection.getInt("animationTicks", 2));

            float progressStart = clampProgress(
                    bossbarSection.getDouble("progressStart", bossbarSection.getDouble("progress", 1.0))
            );

            float progressEnd = clampProgress(
                    bossbarSection.getDouble("progressEnd", progressStart)
            );

            Component title = ComponentSerializerManager.format(player, rawText, placeholders);

            BossBar.Color color = safeColor(colorRaw);
            BossBar.Overlay overlay = safeOverlay(overlayRaw);
            Set<BossBar.Flag> flags = safeFlags(bossbarSection.getStringList("flags"));

            BossBar bossBar = BossBar.bossBar(title, progressStart, color, overlay, flags);
            player.showBossBar(bossBar);

            BukkitTask animationTask = createAnimationTask(bossBar, progressStart, progressEnd, timeTicks, animationRate);

            BukkitTask hideTask = Bukkit.getScheduler().runTaskLater(
                    ConquestMMO.getInstance(),
                    () -> {
                        BossBarEntry currentEntry = activeBars.get(playerId);

                        if (currentEntry == null || currentEntry.bar() != bossBar) {
                            return;
                        }

                        Player onlinePlayer = Bukkit.getPlayer(playerId);

                        if (onlinePlayer != null) {
                            onlinePlayer.hideBossBar(bossBar);
                        }

                        if (currentEntry.animationTask() != null) {
                            currentEntry.animationTask().cancel();
                        }

                        activeBars.remove(playerId);
                    },
                    timeTicks
            );

            activeBars.put(playerId, new BossBarEntry(bossBar, animationTask, hideTask));
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to send bossbar to player " + player.getName() + ".", e);
        }
    }

    /**
     * Clears one player's active bossbar, if present.
     */
    public static void clear(Player player) {
        if (player == null) {
            return;
        }

        BossBarEntry entry = activeBars.remove(player.getUniqueId());

        if (entry == null) {
            return;
        }

        player.hideBossBar(entry.bar());

        if (entry.animationTask() != null) {
            entry.animationTask().cancel();
        }

        if (entry.hideTask() != null) {
            entry.hideTask().cancel();
        }
    }

    /**
     * Clears all active bossbars.
     * Useful on plugin disable or hard reload.
     */
    public static void clearAll() {
        for (Map.Entry<UUID, BossBarEntry> entry : activeBars.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            BossBarEntry bossBarEntry = entry.getValue();

            if (player != null) {
                player.hideBossBar(bossBarEntry.bar());
            }

            if (bossBarEntry.animationTask() != null) {
                bossBarEntry.animationTask().cancel();
            }

            if (bossBarEntry.hideTask() != null) {
                bossBarEntry.hideTask().cancel();
            }
        }

        activeBars.clear();
    }

    /**
     * Creates an optional progress animation task.
     */
    private static BukkitTask createAnimationTask(
            BossBar bossBar,
            float progressStart,
            float progressEnd,
            long timeTicks,
            int animationRate
    ) {
        if (Float.compare(progressStart, progressEnd) == 0) {
            return null;
        }

        int animationSteps = Math.max(1, (int) Math.ceil((double) timeTicks / animationRate));
        float delta = (progressEnd - progressStart) / animationSteps;

        return new BukkitRunnable() {
            @Override
            public void run() {
                float current = bossBar.progress();
                float next = clampProgress(current + delta);

                boolean finished = delta > 0
                        ? next >= progressEnd
                        : next <= progressEnd;

                if (finished) {
                    bossBar.progress(progressEnd);
                    cancel();
                    return;
                }

                bossBar.progress(next);
            }
        }.runTaskTimer(ConquestMMO.getInstance(), 0L, animationRate);
    }

    private static BossBar.Color safeColor(String raw) {
        if (raw == null || raw.isBlank()) {
            return BossBar.Color.WHITE;
        }

        try {
            return BossBar.Color.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return BossBar.Color.WHITE;
        }
    }

    private static BossBar.Overlay safeOverlay(String raw) {
        if (raw == null || raw.isBlank()) {
            return BossBar.Overlay.PROGRESS;
        }

        try {
            return BossBar.Overlay.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return BossBar.Overlay.PROGRESS;
        }
    }

    private static Set<BossBar.Flag> safeFlags(List<String> rawFlags) {
        if (rawFlags == null || rawFlags.isEmpty()) {
            return Set.of();
        }

        Set<BossBar.Flag> flags = new LinkedHashSet<>();

        for (String rawFlag : rawFlags) {
            if (rawFlag == null || rawFlag.isBlank()) {
                continue;
            }

            try {
                flags.add(BossBar.Flag.valueOf(rawFlag.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                log().warning("⚠️\tUnknown bossbar flag: '" + rawFlag + "'");
            }
        }

        return Set.copyOf(flags);
    }

    private static float clampProgress(double progress) {
        return (float) Math.max(0.0, Math.min(1.0, progress));
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }
}