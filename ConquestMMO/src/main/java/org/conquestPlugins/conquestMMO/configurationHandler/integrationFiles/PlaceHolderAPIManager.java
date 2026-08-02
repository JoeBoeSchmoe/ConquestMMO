package org.conquestPlugins.conquestMMO.configurationHandler.integrationFiles;

import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * 📘	PlaceHolderAPIManager
 * Handles PlaceholderAPI hooking, custom placeholder registration,
 * MiniMessage parsing, and custom static placeholder replacement.
 */
public final class PlaceHolderAPIManager {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private static boolean usingPlaceholderAPI = false;
    private static PlaceholderExpansion expansion;

    private PlaceHolderAPIManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Initializes PlaceholderAPI support if enabled and installed.
     *
     * @param configEnabled whether PlaceholderAPI support is enabled in config.yml
     */
    public static void initialize(boolean configEnabled) {
        ConquestMMO plugin = ConquestMMO.getInstance();
        Logger log = plugin.getLogger();

        usingPlaceholderAPI = false;

        if (!configEnabled) {
            log.info("📘\tPlaceholderAPI is disabled in config.yml.");
            return;
        }

        if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            log.warning("⚠️\tPlaceholderAPI is enabled in config.yml, but PlaceholderAPI is not installed.");
            return;
        }

        unregister();

        expansion = new PlaceholderExpansion() {

            @Override
            public @NotNull String getIdentifier() {
                // Final placeholder format:
                // %conquestmmo_version%
                return "conquestmmo";
            }

            @Override
            public @NotNull String getAuthor() {
                return "ConquestCoder";
            }

            @Override
            public @NotNull String getVersion() {
                return plugin.getPluginMeta().getVersion();
            }

            @Override
            public boolean persist() {
                return true;
            }

            @Override
            public boolean canRegister() {
                return true;
            }

            @Override
            public @Nullable String onPlaceholderRequest(Player player, @NotNull String identifier) {
                if (identifier.equalsIgnoreCase("version")) {
                    return plugin.getPluginMeta().getVersion();
                }

                if (identifier.equalsIgnoreCase("prefix")) {
                    return parsePlain(player, ConfigFile.getChatPrefix());
                }

                if (identifier.equalsIgnoreCase("placeholderapi_hooked")) {
                    return usingPlaceholderAPI ? "true" : "false";
                }

                if (identifier.equalsIgnoreCase("vault_enabled")) {
                    return ConfigFile.isVaultEnabled() ? "true" : "false";
                }

                if (identifier.equalsIgnoreCase("world_allowed")) {
                    if (player == null) {
                        return "";
                    }

                    return ConfigFile.isWorldAllowed(player.getWorld()) ? "true" : "false";
                }

                return null;
            }
        };

        if (expansion.register()) {
            usingPlaceholderAPI = true;
            log.info("✅\tPlaceholderAPI hooked successfully. Custom placeholders registered.");
        } else {
            expansion = null;
            log.warning("⚠️\tPlaceholderAPI hook failed. Custom placeholders were not registered.");
        }
    }

    /**
     * Unregisters this plugin's PlaceholderAPI expansion if it was registered.
     */
    public static void unregister() {
        if (expansion == null) {
            return;
        }

        try {
            expansion.unregister();
        } catch (Exception ignored) {
            // PlaceholderAPI may already be unloading/reloading.
        }

        expansion = null;
        usingPlaceholderAPI = false;
    }

    /**
     * @return true if PlaceholderAPI is hooked and available
     */
    public static boolean isUsingPlaceholderAPI() {
        return usingPlaceholderAPI;
    }

    // ---------------------------------------------------------------------
    // MiniMessage Parsing
    // ---------------------------------------------------------------------

    /**
     * Parses a MiniMessage string with custom {placeholders}
     * and PlaceholderAPI %placeholders% applied.
     */
    public static Component parse(@Nullable Player player, String raw, Map<String, String> placeholders) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }

        String parsed = PlaceholderSet.applyToStatic(raw, placeholders);

        if (player != null && usingPlaceholderAPI) {
            parsed = PlaceholderAPI.setPlaceholders(player, parsed);
        }

        return MINI_MESSAGE.deserialize(parsed);
    }

    /**
     * Parses a MiniMessage string without custom placeholders.
     */
    public static Component parse(@Nullable Player player, String raw) {
        return parse(player, raw, Collections.emptyMap());
    }

    /**
     * Parses MiniMessage text and returns plain text.
     * Useful for scoreboards, signs, logs, and placeholders.
     */
    public static String parsePlain(@Nullable Player player, String raw, Map<String, String> placeholders) {
        return PlainTextComponentSerializer.plainText().serialize(parse(player, raw, placeholders));
    }

    /**
     * Parses MiniMessage text and returns plain text without custom placeholders.
     */
    public static String parsePlain(@Nullable Player player, String raw) {
        return parsePlain(player, raw, Collections.emptyMap());
    }

    /**
     * Applies only PlaceholderAPI %placeholders%.
     * Does not apply MiniMessage formatting.
     */
    public static String parsePlaceholders(@Nullable Player player, String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }

        if (player != null && usingPlaceholderAPI) {
            return PlaceholderAPI.setPlaceholders(player, raw);
        }

        return raw;
    }

    // ---------------------------------------------------------------------
    // Static Placeholder Helper
    // ---------------------------------------------------------------------

    /**
     * Helper for building and applying custom {placeholders}.
     */
    public static final class PlaceholderSet {

        private final Map<String, String> placeholders = new HashMap<>();

        public PlaceholderSet add(String key, String value) {
            if (key == null || key.isBlank()) {
                return this;
            }

            placeholders.put(key, value == null ? "" : value);
            return this;
        }

        public Map<String, String> build() {
            return Map.copyOf(placeholders);
        }

        /**
         * Applies custom {placeholders} to a raw string.
         */
        public static String applyToStatic(String raw, Map<String, String> externalPlaceholders) {
            if (raw == null || raw.isEmpty()) {
                return "";
            }

            if (externalPlaceholders == null || externalPlaceholders.isEmpty()) {
                return raw;
            }

            String result = raw;

            for (Map.Entry<String, String> entry : externalPlaceholders.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();

                if (key == null || key.isBlank()) {
                    continue;
                }

                result = result.replace("{" + key + "}", value == null ? "" : value);
            }

            return result;
        }
    }
}