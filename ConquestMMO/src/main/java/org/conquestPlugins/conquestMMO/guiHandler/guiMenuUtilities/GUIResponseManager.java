package org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels.ButtonResponseModel;
import org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 🧩	GUIResponseManager
 * Sends GUI button/filler/navigation responses using the same
 * message detail handlers used by the normal response system.
 * <p>
 * This manager converts ButtonResponseModel back into a temporary
 * in-memory ConfigurationSection, then delegates to:
 * - SoundResponseManager
 * - ParticleResponseManager
 * - EffectResponseManager
 * - BossBarResponseManager
 * - ActionBarResponseManager
 * - TitleResponseManager
 */
public final class GUIResponseManager {

    private GUIResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Sends a GUI response to a player with no custom placeholders.
     *
     * @param player   The receiving player.
     * @param response The GUI response model.
     */
    public static void send(Player player, ButtonResponseModel response) {
        send(player, response, Map.of());
    }

    /**
     * Sends a GUI response to a player.
     *
     * @param player       The receiving player.
     * @param response     The GUI response model.
     * @param placeholders Custom placeholders.
     */
    public static void send(Player player, ButtonResponseModel response, Map<String, String> placeholders) {
        if (player == null || response == null) {
            return;
        }

        Map<String, String> safePlaceholders = placeholders == null ? Map.of() : placeholders;
        ConfigurationSection section = toConfigurationSection(response);

        SoundResponseManager.send(player, section);
        ParticleResponseManager.send(player, section, safePlaceholders);
        EffectResponseManager.send(player, section, safePlaceholders);
        BossBarResponseManager.send(player, section, safePlaceholders);
        ActionBarResponseManager.send(player, section, safePlaceholders);
        TitleResponseManager.send(player, section, safePlaceholders);
    }

    /**
     * Clears active GUI visual responses that have persistent tasks.
     *
     * @param player The player to clear.
     */
    public static void clear(Player player) {
        if (player == null) {
            return;
        }

        ActionBarResponseManager.clear(player);
        BossBarResponseManager.clear(player);
        player.clearTitle();
    }

    /**
     * Clears all active GUI visual response tasks.
     * <p>
     * Useful during plugin reload or shutdown.
     */
    public static void clearAll() {
        ActionBarResponseManager.clearAll();
        BossBarResponseManager.clearAll();
    }

    /**
     * Converts a ButtonResponseModel into a temporary response section
     * shaped like the normal message response YAML.
     *
     * @param response The response model.
     * @return A temporary ConfigurationSection.
     */
    private static ConfigurationSection toConfigurationSection(ButtonResponseModel response) {
        YamlConfiguration configuration = new YamlConfiguration();

        applySound(configuration, response);
        applyParticles(configuration, response);
        applyEffects(configuration, response);
        applyBossbar(configuration, response);
        applyActionbar(configuration, response);
        applyTitle(configuration, response);

        return configuration;
    }

    private static void applySound(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasSound()) {
            return;
        }

        ConfigurationSection soundSection = configuration.createSection("sound");
        soundSection.set("type", response.getSoundType());
        soundSection.set("volume", response.getSoundVolume());
        soundSection.set("pitch", response.getSoundPitch());
    }

    private static void applyParticles(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasParticles()) {
            return;
        }

        List<Map<String, Object>> particles = new ArrayList<>();

        for (ButtonResponseModel.ParticleData particle : response.getParticles()) {
            if (particle == null || particle.getType() == null || particle.getType().isBlank()) {
                continue;
            }

            Map<String, Object> particleMap = new LinkedHashMap<>();
            particleMap.put("type", particle.getType());
            particleMap.put("count", particle.getCount());
            particleMap.put("offset", List.of(
                    particle.getOffsetX(),
                    particle.getOffsetY(),
                    particle.getOffsetZ()
            ));
            particleMap.put("speed", particle.getSpeed());

            particles.add(particleMap);
        }

        if (!particles.isEmpty()) {
            configuration.set("particles", particles);
        }
    }

    private static void applyEffects(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasEffects()) {
            return;
        }

        List<Map<String, Object>> effects = new ArrayList<>();

        for (ButtonResponseModel.EffectData effect : response.getEffects()) {
            if (effect == null || effect.getType() == null || effect.getType().isBlank()) {
                continue;
            }

            Map<String, Object> effectMap = new LinkedHashMap<>();
            effectMap.put("type", effect.getType());
            effectMap.put("amplifier", effect.getAmplifier());
            effectMap.put("duration", effect.getDuration());

            effects.add(effectMap);
        }

        if (!effects.isEmpty()) {
            configuration.set("effects", effects);
        }
    }

    private static void applyBossbar(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasBossbar()) {
            return;
        }

        ConfigurationSection bossbarSection = configuration.createSection("bossbar");
        bossbarSection.set("text", response.getBossbarText());
        bossbarSection.set("color", response.getBossbarColor());
        bossbarSection.set("overlay", response.getBossbarOverlay());
        bossbarSection.set("time", response.getBossbarTime());
        bossbarSection.set("progress", response.getBossbarProgress());
        bossbarSection.set("flags", response.getBossbarFlags());
    }

    private static void applyActionbar(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasActionbar()) {
            return;
        }

        ConfigurationSection actionbarSection = configuration.createSection("actionbar");
        actionbarSection.set("text", response.getActionbarText());
        actionbarSection.set("duration", response.getActionbarDuration());
    }

    private static void applyTitle(YamlConfiguration configuration, ButtonResponseModel response) {
        if (!response.hasTitle()) {
            return;
        }

        ConfigurationSection titleSection = configuration.createSection("title");
        titleSection.set("text", response.getTitleText());
        titleSection.set("subtitle", response.getTitleSubtitle());

        ConfigurationSection timingsSection = titleSection.createSection("timings");
        timingsSection.set("fadeIn", response.getTitleFadeIn());
        timingsSection.set("stay", response.getTitleStay());
        timingsSection.set("fadeOut", response.getTitleFadeOut());
    }
}