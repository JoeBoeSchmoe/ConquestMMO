package org.conquestPlugins.conquestMMO.cooldownHandler;

import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * ⏱️	CommandCooldownManager
 * Manages cooldown enforcement for player commands to prevent spam.
 * <p>
 * Configurable in config.yml at:
 * general.cooldowns.command-delay-ms
 * <p>
 * Also hard-throttles command cooldown warning responses so malicious players
 * cannot spam expensive feedback like sounds, particles, titles, bossbars,
 * and actionbars hundreds of times per second.
 */
public final class CommandCooldownManager {

    private static final String GLOBAL_SCOPE = "global";

    /**
     * Hard minimum gap between "command on cooldown" warning responses.
     * <p>
     * The command is still blocked every time, but the warning response
     * is only sent occasionally.
     */
    private static final long COOLDOWN_RESPONSE_GAP_MS = 750L;

    private static final ConcurrentMap<CooldownKey, Long> commandCooldowns = new ConcurrentHashMap<>();
    private static final ConcurrentMap<CooldownKey, Long> responseCooldowns = new ConcurrentHashMap<>();

    private CommandCooldownManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Attempts to use the global command cooldown.
     *
     * @param uuid player UUID
     * @return true if allowed and marked, false if still on cooldown
     */
    public static boolean tryUse(UUID uuid) {
        return tryUse(uuid, GLOBAL_SCOPE);
    }

    /**
     * Attempts to use a scoped command cooldown.
     * <p>
     * Example scopes:
     * - "reload"
     * - "help"
     * - "admin"
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return true if allowed and marked, false if still on cooldown
     */
    public static boolean tryUse(UUID uuid, String scope) {
        return tryUse(uuid, scope, getConfiguredCooldownMs(), commandCooldowns);
    }

    /**
     * Attempts to send the global command cooldown warning response.
     * <p>
     * This does not control whether the command is blocked.
     * It only controls whether the warning response should be sent.
     *
     * @param uuid player UUID
     * @return true if the warning response may be sent
     */
    public static boolean trySendCooldownResponse(UUID uuid) {
        return trySendCooldownResponse(uuid, GLOBAL_SCOPE);
    }

    /**
     * Attempts to send a scoped command cooldown warning response.
     *
     * @param uuid  player UUID
     * @param scope response throttle scope
     * @return true if the warning response may be sent
     */
    public static boolean trySendCooldownResponse(UUID uuid, String scope) {
        return tryUse(uuid, scope, COOLDOWN_RESPONSE_GAP_MS, responseCooldowns);
    }

    /**
     * Checks if the player is on the global command cooldown.
     *
     * @param uuid player UUID
     * @return true if cooldown is active
     */
    public static boolean isOnCooldown(UUID uuid) {
        return isOnCooldown(uuid, GLOBAL_SCOPE);
    }

    /**
     * Checks if the player is on a scoped command cooldown.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return true if cooldown is active
     */
    public static boolean isOnCooldown(UUID uuid, String scope) {
        return isOnCooldown(uuid, scope, getConfiguredCooldownMs(), commandCooldowns);
    }

    /**
     * Checks if the player is on the global cooldown response throttle.
     *
     * @param uuid player UUID
     * @return true if response throttle is active
     */
    public static boolean isCooldownResponseThrottled(UUID uuid) {
        return isCooldownResponseThrottled(uuid, GLOBAL_SCOPE);
    }

    /**
     * Checks if the player is on a scoped cooldown response throttle.
     *
     * @param uuid  player UUID
     * @param scope response throttle scope
     * @return true if response throttle is active
     */
    public static boolean isCooldownResponseThrottled(UUID uuid, String scope) {
        return isOnCooldown(uuid, scope, COOLDOWN_RESPONSE_GAP_MS, responseCooldowns);
    }

    /**
     * Marks the player as having used the global command cooldown now.
     *
     * @param uuid player UUID
     */
    public static void mark(UUID uuid) {
        mark(uuid, GLOBAL_SCOPE);
    }

    /**
     * Marks the player as having used a scoped command cooldown now.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     */
    public static void mark(UUID uuid, String scope) {
        mark(uuid, scope, commandCooldowns);
    }

    /**
     * Marks the player as having received a command cooldown warning response now.
     *
     * @param uuid player UUID
     */
    public static void markCooldownResponse(UUID uuid) {
        markCooldownResponse(uuid, GLOBAL_SCOPE);
    }

    /**
     * Marks the player as having received a scoped command cooldown warning response now.
     *
     * @param uuid  player UUID
     * @param scope response throttle scope
     */
    public static void markCooldownResponse(UUID uuid, String scope) {
        mark(uuid, scope, responseCooldowns);
    }

    /**
     * Gets remaining global command cooldown time.
     *
     * @param uuid player UUID
     * @return milliseconds remaining
     */
    public static long getRemaining(UUID uuid) {
        return getRemaining(uuid, GLOBAL_SCOPE);
    }

    /**
     * Gets remaining scoped command cooldown time.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     * @return milliseconds remaining
     */
    public static long getRemaining(UUID uuid, String scope) {
        return getRemaining(uuid, scope, getConfiguredCooldownMs(), commandCooldowns);
    }

    /**
     * Gets remaining global command cooldown warning response throttle time.
     *
     * @param uuid player UUID
     * @return milliseconds remaining
     */
    public static long getCooldownResponseRemaining(UUID uuid) {
        return getCooldownResponseRemaining(uuid, GLOBAL_SCOPE);
    }

    /**
     * Gets remaining scoped command cooldown warning response throttle time.
     *
     * @param uuid  player UUID
     * @param scope response throttle scope
     * @return milliseconds remaining
     */
    public static long getCooldownResponseRemaining(UUID uuid, String scope) {
        return getRemaining(uuid, scope, COOLDOWN_RESPONSE_GAP_MS, responseCooldowns);
    }

    /**
     * Clears all command cooldowns and response throttles for one player.
     *
     * @param uuid player UUID
     */
    public static void clear(UUID uuid) {
        if (uuid == null) {
            return;
        }

        commandCooldowns.keySet().removeIf(key -> key.uuid().equals(uuid));
        responseCooldowns.keySet().removeIf(key -> key.uuid().equals(uuid));
    }

    /**
     * Clears one scoped command cooldown and response throttle for one player.
     *
     * @param uuid  player UUID
     * @param scope cooldown scope
     */
    public static void clear(UUID uuid, String scope) {
        if (uuid == null) {
            return;
        }

        CooldownKey key = new CooldownKey(uuid, normalizeScope(scope));

        commandCooldowns.remove(key);
        responseCooldowns.remove(key);
    }

    /**
     * Clears all active command cooldowns and response throttles.
     */
    public static void clearAll() {
        commandCooldowns.clear();
        responseCooldowns.clear();
    }

    /**
     * Removes expired command cooldown and response throttle entries.
     * Useful during plugin reloads or occasional cleanup.
     */
    public static void clearExpired() {
        long now = System.currentTimeMillis();
        long commandCooldownMs = getConfiguredCooldownMs();

        if (commandCooldownMs <= 0) {
            commandCooldowns.clear();
        } else {
            commandCooldowns.entrySet().removeIf(entry -> now - entry.getValue() >= commandCooldownMs);
        }

        responseCooldowns.entrySet().removeIf(entry -> now - entry.getValue() >= COOLDOWN_RESPONSE_GAP_MS);
    }

    /**
     * Shared attempt logic.
     */
    private static boolean tryUse(
            UUID uuid,
            String scope,
            long cooldownMs,
            ConcurrentMap<CooldownKey, Long> cooldownMap
    ) {
        if (uuid == null || cooldownMs <= 0) {
            return true;
        }

        if (isOnCooldown(uuid, scope, cooldownMs, cooldownMap)) {
            return false;
        }

        mark(uuid, scope, cooldownMap);
        return true;
    }

    /**
     * Shared cooldown check logic.
     */
    private static boolean isOnCooldown(
            UUID uuid,
            String scope,
            long cooldownMs,
            ConcurrentMap<CooldownKey, Long> cooldownMap
    ) {
        if (uuid == null || cooldownMs <= 0) {
            return false;
        }

        long now = System.currentTimeMillis();
        long lastUsed = cooldownMap.getOrDefault(new CooldownKey(uuid, normalizeScope(scope)), 0L);

        return now - lastUsed < cooldownMs;
    }

    /**
     * Shared mark logic.
     */
    private static void mark(
            UUID uuid,
            String scope,
            ConcurrentMap<CooldownKey, Long> cooldownMap
    ) {
        if (uuid == null) {
            return;
        }

        cooldownMap.put(new CooldownKey(uuid, normalizeScope(scope)), System.currentTimeMillis());
    }

    /**
     * Shared remaining-time logic.
     */
    private static long getRemaining(
            UUID uuid,
            String scope,
            long cooldownMs,
            ConcurrentMap<CooldownKey, Long> cooldownMap
    ) {
        if (uuid == null || cooldownMs <= 0) {
            return 0L;
        }

        long now = System.currentTimeMillis();
        long lastUsed = cooldownMap.getOrDefault(new CooldownKey(uuid, normalizeScope(scope)), 0L);

        return Math.max(0L, cooldownMs - (now - lastUsed));
    }

    /**
     * Gets command cooldown duration from config.yml.
     */
    private static long getConfiguredCooldownMs() {
        return Math.max(0L, ConfigFile.getCommandCooldownMs());
    }

    private static String normalizeScope(String scope) {
        if (scope == null || scope.isBlank()) {
            return GLOBAL_SCOPE;
        }

        return scope.trim().toLowerCase(Locale.ROOT);
    }

    private record CooldownKey(UUID uuid, String scope) {}
}