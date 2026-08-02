package org.conquestPlugins.conquestMMO.cooldownHandler;

import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 🧊	InteractionCooldownManager
 * Manages cooldown enforcement for player interaction-based actions.
 *
 * Configurable in config.yml at:
 * general.cooldowns.interaction-delay-ms
 */
public final class InteractionCooldownManager {

    private static final String GLOBAL_SCOPE = "global";
    private static final long DEFAULT_COOLDOWN_MS = 250L;

    private static final ConcurrentMap<CooldownKey, Long> cooldowns = new ConcurrentHashMap<>();

    private InteractionCooldownManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Attempts to use the global interaction cooldown.
     *
     * @param uuid player UUID
     * @return true if allowed and marked, false if still on cooldown
     */
    public static boolean tryUse(UUID uuid) {
        return tryUse(uuid, GLOBAL_SCOPE);
    }

    /**
     * Attempts to use a scoped interaction cooldown.
     *
     * Example scopes:
     * - "right-click-block"
     * - "right-click-item"
     * - "entity-interact"
     * - "custom-item-use"
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return true if allowed and marked, false if still on cooldown
     */
    public static boolean tryUse(UUID uuid, String scope) {
        if (isOnCooldown(uuid, scope)) {
            return false;
        }

        mark(uuid, scope);
        return true;
    }

    /**
     * Checks if the player is on the global interaction cooldown.
     *
     * @param uuid player UUID
     * @return true if cooldown is active
     */
    public static boolean isOnCooldown(UUID uuid) {
        return isOnCooldown(uuid, GLOBAL_SCOPE);
    }

    /**
     * Checks if the player is on a scoped interaction cooldown.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return true if cooldown is active
     */
    public static boolean isOnCooldown(UUID uuid, String scope) {
        if (uuid == null) {
            return false;
        }

        long cooldownMs = getConfiguredCooldownMs();

        if (cooldownMs <= 0) {
            return false;
        }

        long now = System.currentTimeMillis();
        long lastUsed = cooldowns.getOrDefault(new CooldownKey(uuid, normalizeScope(scope)), 0L);

        return now - lastUsed < cooldownMs;
    }

    /**
     * Marks the player as having used the global interaction cooldown now.
     *
     * @param uuid player UUID
     */
    public static void mark(UUID uuid) {
        mark(uuid, GLOBAL_SCOPE);
    }

    /**
     * Marks the player as having used a scoped interaction action now.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     */
    public static void mark(UUID uuid, String scope) {
        if (uuid == null) {
            return;
        }

        cooldowns.put(new CooldownKey(uuid, normalizeScope(scope)), System.currentTimeMillis());
    }

    /**
     * Gets remaining global interaction cooldown time.
     *
     * @param uuid player UUID
     * @return milliseconds remaining
     */
    public static long getRemaining(UUID uuid) {
        return getRemaining(uuid, GLOBAL_SCOPE);
    }

    /**
     * Gets remaining scoped interaction cooldown time.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return milliseconds remaining
     */
    public static long getRemaining(UUID uuid, String scope) {
        if (uuid == null) {
            return 0L;
        }

        long cooldownMs = getConfiguredCooldownMs();

        if (cooldownMs <= 0) {
            return 0L;
        }

        long now = System.currentTimeMillis();
        long lastUsed = cooldowns.getOrDefault(new CooldownKey(uuid, normalizeScope(scope)), 0L);

        return Math.max(0L, cooldownMs - (now - lastUsed));
    }

    /**
     * Clears all interaction cooldowns for one player.
     *
     * @param uuid player UUID
     */
    public static void clear(UUID uuid) {
        if (uuid == null) {
            return;
        }

        cooldowns.keySet().removeIf(key -> key.uuid().equals(uuid));
    }

    /**
     * Clears one scoped interaction cooldown for one player.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     */
    public static void clear(UUID uuid, String scope) {
        if (uuid == null) {
            return;
        }

        cooldowns.remove(new CooldownKey(uuid, normalizeScope(scope)));
    }

    /**
     * Clears all active interaction cooldowns.
     */
    public static void clearAll() {
        cooldowns.clear();
    }

    /**
     * Removes expired interaction cooldown entries.
     * Useful during plugin reloads or occasional cleanup.
     */
    public static void clearExpired() {
        long now = System.currentTimeMillis();
        long cooldownMs = getConfiguredCooldownMs();

        cooldowns.entrySet().removeIf(entry -> now - entry.getValue() >= cooldownMs);
    }

    /**
     * Gets interaction cooldown duration from config.yml.
     */
    private static long getConfiguredCooldownMs() {
        return Math.max(0L, ConfigFile.getInteractionCooldownMs());
    }

    private static String normalizeScope(String scope) {
        if (scope == null || scope.isBlank()) {
            return GLOBAL_SCOPE;
        }

        return scope.trim().toLowerCase(Locale.ROOT);
    }

    private record CooldownKey(UUID uuid, String scope) {}
}