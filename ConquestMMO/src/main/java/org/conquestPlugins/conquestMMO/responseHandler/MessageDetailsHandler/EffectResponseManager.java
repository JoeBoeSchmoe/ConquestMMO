package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧪	EffectResponseManager
 * Handles applying potion effects from structured response sections.
 */
public final class EffectResponseManager {

    private static final Logger log = ConquestMMO.getInstance().getLogger();

    private EffectResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Applies potion effects to the player if defined in the message section.
     * <p>
     * Expected YAML:
     * effects: [ { type: SPEED, amplifier: 0, duration: 60 } ]
     * <p>
     * Optional fields:
     * ambient: true
     * particles: true
     * icon: true
     *
     * @param player       player to apply effects to
     * @param section      message config section containing effects list
     * @param placeholders unused here, kept for consistent response manager signature
     */
    public static void send(Player player, ConfigurationSection section, Map<String, String> placeholders) {
        if (player == null || section == null) {
            return;
        }

        if (!section.isList("effects")) {
            return;
        }

        List<Map<?, ?>> effects = section.getMapList("effects");

        if (effects.isEmpty()) {
            return;
        }

        for (Map<?, ?> rawEffect : effects) {
            applyEffect(player, rawEffect);
        }
    }

    /**
     * Applies one configured potion effect.
     */
    private static void applyEffect(Player player, Map<?, ?> rawEffect) {
        try {
            String typeRaw = parseString(rawEffect.get("type"));

            if (typeRaw.isBlank()) {
                return;
            }

            PotionEffectType type = resolvePotionEffectType(typeRaw);

            if (type == null) {
                log.warning("⚠️\tUnknown potion effect type '" + typeRaw + "' for player " + player.getName() + ".");
                return;
            }

            int amplifier = Math.max(0, parseInt(rawEffect.get("amplifier"), 0));
            int duration = Math.max(1, parseInt(rawEffect.get("duration"), 100));
            boolean ambient = parseBoolean(rawEffect.get("ambient"));
            boolean showParticles = parseBoolean(rawEffect.get("particles"));
            boolean showIcon = parseBoolean(rawEffect.get("icon"));

            PotionEffect potionEffect = new PotionEffect(
                    type,
                    duration,
                    amplifier,
                    ambient,
                    showParticles,
                    showIcon
            );

            player.addPotionEffect(potionEffect);
        } catch (Exception e) {
            log.log(Level.WARNING, "⚠️\tFailed to apply potion effect to player " + player.getName() + ".", e);
        }
    }

    /**
     * Resolves configured effect names through the modern Bukkit registry.
     * <p>
     * Accepts:
     * - SPEED
     * - speed
     * - minecraft:speed
     * - SLOW_FALLING
     * - slow_falling
     */
    private static PotionEffectType resolvePotionEffectType(String raw) {
        String normalized = raw.trim().toLowerCase(Locale.ROOT);

        if (normalized.isBlank()) {
            return null;
        }

        normalized = normalized.replace(' ', '_');

        NamespacedKey key;

        if (normalized.contains(":")) {
            key = NamespacedKey.fromString(normalized);
        } else {
            key = NamespacedKey.minecraft(normalized);
        }

        if (key == null) {
            return null;
        }

        return Registry.POTION_EFFECT_TYPE.get(key);
    }

    private static String parseString(Object object) {
        if (object == null) {
            return "";
        }

        return String.valueOf(object);
    }

    private static int parseInt(Object object, int defaultValue) {
        if (object instanceof Number number) {
            return number.intValue();
        }

        if (object == null) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(object.toString());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private static boolean parseBoolean(Object object) {
        if (object instanceof Boolean bool) {
            return bool;
        }

        if (object == null) {
            return true;
        }

        try {
            return Boolean.parseBoolean(object.toString());
        } catch (Exception ignored) {
            return true;
        }
    }
}