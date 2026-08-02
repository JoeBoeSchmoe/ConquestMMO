package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.conquestPlugins.conquestMMO.ConquestMMO;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 💨	ParticleResponseManager
 * Handles spawning particles from structured response sections.
 */
public final class ParticleResponseManager {

    private static final Map<String, String> PARTICLE_ALIASES = createParticleAliases();

    private ParticleResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Spawns particles for the player if defined in the message section.
     * <p>
     * Expected YAML:
     * particles: [ { type: SMOKE, count: 3, offset: [0.1, 0.3, 0.1], speed: 0.01 } ]
     * <p>
     * Supported optional fields:
     * force: true
     * height: 1.0
     *
     * @param player       player to display particles to
     * @param section      message config section containing particles list
     * @param placeholders unused here, kept for consistent response manager signature
     */
    public static void send(Player player, ConfigurationSection section, Map<String, String> placeholders) {
        if (player == null || section == null) {
            return;
        }

        if (!section.isList("particles")) {
            return;
        }

        List<Map<?, ?>> particles = section.getMapList("particles");

        if (particles.isEmpty()) {
            return;
        }

        for (Map<?, ?> particleData : particles) {
            spawnParticle(player, particleData);
        }
    }

    /**
     * Backwards-compatible alias.
     */
    public static void play(Player player, ConfigurationSection section) {
        send(player, section, Map.of());
    }

    /**
     * Spawns one configured particle safely.
     */
    private static void spawnParticle(Player player, Map<?, ?> data) {
        try {
            String typeRaw = parseString(data.get("type"));

            if (typeRaw.isBlank()) {
                log().warning("⚠️\tMissing particle type for player " + player.getName() + ".");
                return;
            }

            Particle particle = resolveParticle(typeRaw);

            if (particle == null) {
                log().warning("⚠️\tInvalid particle type in config: '" + typeRaw + "'.");
                return;
            }

            if (requiresSpecialData(particle)) {
                log().warning("⚠️\tParticle '" + particle.name() + "' requires special data type '"
                        + particle.getDataType().getSimpleName()
                        + "' and was skipped for player " + player.getName() + ".");
                return;
            }

            int count = Math.max(1, parseInt(data.get("count")));
            double speed = Math.max(0.0, parseDouble(data.get("speed"), 0.01));
            boolean force = parseBoolean(data.get("force"));
            double height = parseDouble(data.get("height"), 1.0);

            Vector offset = parseOffset(data.get("offset"));
            Location location = player.getLocation().add(0.0, height, 0.0);

            player.spawnParticle(
                    particle,
                    location,
                    count,
                    offset.getX(),
                    offset.getY(),
                    offset.getZ(),
                    speed,
                    null,
                    force
            );
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to spawn particle for player " + player.getName() + ".", e);
        }
    }

    /**
     * Resolves current particle names and common old aliases.
     */
    private static Particle resolveParticle(String raw) {
        String normalized = raw
                .trim()
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_')
                .replace('-', '_');

        normalized = PARTICLE_ALIASES.getOrDefault(normalized, normalized);

        try {
            return Particle.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Returns true if the particle needs typed data that this simple foundation
     * does not support yet.
     */
    private static boolean requiresSpecialData(Particle particle) {
        Class<?> dataType = particle.getDataType();
        return dataType != Void.class && dataType != Void.TYPE;
    }

    /**
     * Parses offset: [x, y, z]
     */
    private static Vector parseOffset(Object raw) {
        if (raw instanceof List<?> list && list.size() == 3) {
            try {
                double x = Double.parseDouble(String.valueOf(list.get(0)));
                double y = Double.parseDouble(String.valueOf(list.get(1)));
                double z = Double.parseDouble(String.valueOf(list.get(2)));

                return new Vector(x, y, z);
            } catch (Exception ignored) {
                return new Vector(0.0, 0.0, 0.0);
            }
        }

        return new Vector(0.0, 0.0, 0.0);
    }

    private static String parseString(Object object) {
        if (object == null) {
            return "";
        }

        return String.valueOf(object);
    }

    private static int parseInt(Object object) {
        if (object instanceof Number number) {
            return number.intValue();
        }

        if (object == null) {
            return 1;
        }

        try {
            return Integer.parseInt(object.toString());
        } catch (Exception ignored) {
            return 1;
        }
    }

    private static double parseDouble(Object object, double defaultValue) {
        if (object instanceof Number number) {
            return number.doubleValue();
        }

        if (object == null) {
            return defaultValue;
        }

        try {
            return Double.parseDouble(object.toString());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private static boolean parseBoolean(Object object) {
        if (object instanceof Boolean bool) {
            return bool;
        }

        if (object == null) {
            return false;
        }

        try {
            return Boolean.parseBoolean(object.toString());
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Common old Bukkit/Spigot particle names mapped to modern names.
     */
    private static Map<String, String> createParticleAliases() {
        Map<String, String> aliases = new HashMap<>();

        aliases.put("SMOKE_NORMAL", "SMOKE");
        aliases.put("SMOKE_LARGE", "LARGE_SMOKE");
        aliases.put("FIREWORKS_SPARK", "FIREWORK");
        aliases.put("ENCHANTMENT_TABLE", "ENCHANT");
        aliases.put("CRIT_MAGIC", "ENCHANTED_HIT");

        aliases.put("VILLAGER_HAPPY", "HAPPY_VILLAGER");
        aliases.put("VILLAGER_ANGRY", "ANGRY_VILLAGER");

        aliases.put("SPELL", "EFFECT");
        aliases.put("SPELL_INSTANT", "INSTANT_EFFECT");
        aliases.put("SPELL_WITCH", "WITCH");

        aliases.put("WATER_BUBBLE", "BUBBLE");
        aliases.put("WATER_SPLASH", "SPLASH");

        aliases.put("SLIME", "ITEM_SLIME");
        aliases.put("SNOWBALL", "ITEM_SNOWBALL");

        return Map.copyOf(aliases);
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }
}