package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🔊	SoundResponseManager
 * Handles playing configured sound effects from structured response sections.
 */
public final class SoundResponseManager {

    private static final Logger log = ConquestMMO.getInstance().getLogger();

    private SoundResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Plays a sound to a player if defined in the message section.
     * <p>
     * Expected YAML:
     * sound: { type: UI_BUTTON_CLICK, volume: 1.0, pitch: 1.0 }
     * <p>
     * Optional YAML:
     * sound: { type: UI_BUTTON_CLICK, category: MASTER, volume: 1.0, pitch: 1.0 }
     *
     * @param player  player to receive the sound
     * @param section message config section containing sound data
     */
    public static void send(Player player, ConfigurationSection section) {
        if (player == null || section == null) {
            return;
        }

        ConfigurationSection soundSection = section.getConfigurationSection("sound");

        if (soundSection == null) {
            return;
        }

        String typeRaw = soundSection.getString("type", "");

        if (typeRaw.isBlank()) {
            return;
        }

        try {
            Optional<String> optionalSoundKey = SoundCompactModel.match(typeRaw);

            if (optionalSoundKey.isEmpty()) {
                return;
            }

            String soundKey = optionalSoundKey.get();

            SoundCategory category = safeCategory(soundSection.getString("category", "MASTER"));
            float volume = safeFloat(soundSection.getDouble("volume", 1.0));
            float pitch = safeFloat(soundSection.getDouble("pitch", 1.0));

            player.playSound(player.getLocation(), soundKey, category, volume, pitch);
        } catch (Exception e) {
            log.log(Level.WARNING, "⚠️\tFailed to play sound for player " + player.getName() + ".", e);
        }
    }

    /**
     * Backwards-compatible alias.
     */
    public static void play(Player player, ConfigurationSection section) {
        send(player, section);
    }

    private static SoundCategory safeCategory(String raw) {
        if (raw == null || raw.isBlank()) {
            return SoundCategory.MASTER;
        }

        try {
            return SoundCategory.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return SoundCategory.MASTER;
        }
    }

    private static float safeFloat(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return (float) 1.0;
        }

        return (float) value;
    }

    /**
     * 🎵	SoundCompactModel
     * Private sound resolver for compact config names, legacy aliases,
     * Bukkit-style enum names, Mojang sound keys, and namespaced custom sounds.
     */
    private static final class SoundCompactModel {

        private static final Map<String, String> ALIASES = createAliases();

        private SoundCompactModel() {
            // Utility class — prevent instantiation
        }

        /**
         * Attempts to resolve a configured sound into a playable namespaced sound key.
         * <p>
         * Accepts:
         * - UI_BUTTON_CLICK
         * - ui_button_click
         * - click
         * - block.note_block.bass
         * - minecraft:block.note_block.bass
         * - customnamespace:custom_sound
         */
        private static Optional<String> match(String input) {
            if (input == null || input.isBlank()) {
                return Optional.empty();
            }

            String raw = input.trim();
            String compact = compact(raw);

            String alias = ALIASES.get(compact);

            if (alias != null) {
                return Optional.of(alias);
            }

            Optional<String> registryMatch = matchRegistryExact(compact);

            if (registryMatch.isPresent()) {
                return registryMatch;
            }

            Optional<String> suffixMatch = matchRegistrySuffix(compact);

            if (suffixMatch.isPresent()) {
                return suffixMatch;
            }

            if (isNamespaced(raw)) {
                return Optional.of(normalizeNamespaced(raw));
            }

            if (raw.contains(".")) {
                return Optional.of("minecraft:" + raw.toLowerCase(Locale.ROOT));
            }

            log.warning("⚠️\tUnknown or unsupported sound: '" + input + "'");
            return Optional.empty();
        }

        /**
         * Exact registry match.
         * <p>
         * Example:
         * UI_BUTTON_CLICK -> minecraft:ui.button.click
         */
        private static Optional<String> matchRegistryExact(String compactInput) {
            return Registry.SOUND_EVENT.stream()
                    .map(Registry.SOUND_EVENT::getKey)
                    .filter(Objects::nonNull)
                    .map(NamespacedKey::toString)
                    .filter(key -> compact(key).equals(compactInput))
                    .findFirst();
        }


        /**
         * Suffix registry match.
         * <p>
         * Example:
         * pling -> minecraft:block.note_block.pling
         */
        private static Optional<String> matchRegistrySuffix(String compactInput) {
            return Registry.SOUND_EVENT.stream()
                    .map(Registry.SOUND_EVENT::getKey)
                    .filter(Objects::nonNull)
                    .map(NamespacedKey::toString)
                    .filter(key -> compact(key).endsWith(compactInput))
                    .findFirst();
        }

        /**
         * Converts input into a loose comparison format.
         * <p>
         * Examples:
         * UI_BUTTON_CLICK               -> uibuttonclick
         * minecraft:ui.button.click     -> uibuttonclick
         * block.note_block.bass         -> blocknoteblockbass
         * BLOCK_NOTE_BLOCK_BASS         -> blocknoteblockbass
         */
        private static String compact(String input) {
            String normalized = input.trim().toLowerCase(Locale.ROOT);

            if (normalized.startsWith("minecraft:")) {
                normalized = normalized.substring("minecraft:".length());
            }

            return normalized
                    .replace(":", "")
                    .replace(".", "")
                    .replace("_", "")
                    .replace("-", "")
                    .replace(" ", "");
        }

        private static boolean isNamespaced(String input) {
            return input.contains(":");
        }

        private static String normalizeNamespaced(String input) {
            return input.trim()
                    .toLowerCase(Locale.ROOT)
                    .replace(" ", "_");
        }

        /**
         * Common shorthand, legacy, and old Bukkit-style sound aliases.
         */
        private static Map<String, String> createAliases() {
            Map<String, String> aliases = new HashMap<>();

            aliases.put(compact("click"), "minecraft:ui.button.click");
            aliases.put(compact("ui_button_click"), "minecraft:ui.button.click");
            aliases.put(compact("UI_BUTTON_CLICK"), "minecraft:ui.button.click");

            aliases.put(compact("note_bass"), "minecraft:block.note_block.bass");
            aliases.put(compact("block_note_block_bass"), "minecraft:block.note_block.bass");
            aliases.put(compact("BLOCK_NOTE_BLOCK_BASS"), "minecraft:block.note_block.bass");
            aliases.put(compact("block.note_block.bass"), "minecraft:block.note_block.bass");

            aliases.put(compact("note_hat"), "minecraft:block.note_block.hat");
            aliases.put(compact("block_note_block_hat"), "minecraft:block.note_block.hat");
            aliases.put(compact("BLOCK_NOTE_BLOCK_HAT"), "minecraft:block.note_block.hat");
            aliases.put(compact("block.note_block.hat"), "minecraft:block.note_block.hat");

            aliases.put(compact("note_pling"), "minecraft:block.note_block.pling");
            aliases.put(compact("block_note_block_pling"), "minecraft:block.note_block.pling");
            aliases.put(compact("BLOCK_NOTE_BLOCK_PLING"), "minecraft:block.note_block.pling");
            aliases.put(compact("block.note_block.pling"), "minecraft:block.note_block.pling");

            aliases.put(compact("chest_open"), "minecraft:block.chest.open");
            aliases.put(compact("block_chest_open"), "minecraft:block.chest.open");
            aliases.put(compact("BLOCK_CHEST_OPEN"), "minecraft:block.chest.open");
            aliases.put(compact("block.chest.open"), "minecraft:block.chest.open");

            aliases.put(compact("chest_close"), "minecraft:block.chest.close");
            aliases.put(compact("block_chest_close"), "minecraft:block.chest.close");
            aliases.put(compact("BLOCK_CHEST_CLOSE"), "minecraft:block.chest.close");
            aliases.put(compact("block.chest.close"), "minecraft:block.chest.close");

            aliases.put(compact("entity_experience_orb_pickup"), "minecraft:entity.experience_orb.pickup");
            aliases.put(compact("ENTITY_EXPERIENCE_ORB_PICKUP"), "minecraft:entity.experience_orb.pickup");
            aliases.put(compact("entity.experience_orb.pickup"), "minecraft:entity.experience_orb.pickup");

            aliases.put(compact("entity_player_levelup"), "minecraft:entity.player.levelup");
            aliases.put(compact("ENTITY_PLAYER_LEVELUP"), "minecraft:entity.player.levelup");
            aliases.put(compact("entity.player.levelup"), "minecraft:entity.player.levelup");

            return Map.copyOf(aliases);
        }
    }
}