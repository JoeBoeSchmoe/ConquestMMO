package org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels;

import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 🧩	ButtonResponseModel
 * Stores every reusable GUI button response feature in one model.
 * <p>
 * Supports:
 * - Sound
 * - Particles
 * - Effects
 * - Bossbar
 * - Actionbar
 * - Title
 */
public class ButtonResponseModel {

    private final String responseId;

    private final String soundType;
    private final float soundVolume;
    private final float soundPitch;

    private final List<ParticleData> particles;
    private final List<EffectData> effects;

    private final String bossbarText;
    private final String bossbarColor;
    private final String bossbarOverlay;
    private final int bossbarTime;
    private final double bossbarProgress;
    private final List<String> bossbarFlags;

    private final String actionbarText;
    private final int actionbarDuration;

    private final String titleText;
    private final String titleSubtitle;
    private final int titleFadeIn;
    private final int titleStay;
    private final int titleFadeOut;

    public ButtonResponseModel(
            String responseId,
            String soundType,
            float soundVolume,
            float soundPitch,
            List<ParticleData> particles,
            List<EffectData> effects,
            String bossbarText,
            String bossbarColor,
            String bossbarOverlay,
            int bossbarTime,
            double bossbarProgress,
            List<String> bossbarFlags,
            String actionbarText,
            int actionbarDuration,
            String titleText,
            String titleSubtitle,
            int titleFadeIn,
            int titleStay,
            int titleFadeOut
    ) {
        this.responseId = responseId;

        this.soundType = soundType;
        this.soundVolume = soundVolume;
        this.soundPitch = soundPitch;

        this.particles = particles;
        this.effects = effects;

        this.bossbarText = bossbarText;
        this.bossbarColor = bossbarColor;
        this.bossbarOverlay = bossbarOverlay;
        this.bossbarTime = bossbarTime;
        this.bossbarProgress = bossbarProgress;
        this.bossbarFlags = bossbarFlags;

        this.actionbarText = actionbarText;
        this.actionbarDuration = actionbarDuration;

        this.titleText = titleText;
        this.titleSubtitle = titleSubtitle;
        this.titleFadeIn = titleFadeIn;
        this.titleStay = titleStay;
        this.titleFadeOut = titleFadeOut;
    }

    /**
     * Builds a button response model from a menu.responses.<responseId> section.
     *
     * @param responseId The configured response key.
     * @param section    The response configuration section.
     * @return A loaded ButtonResponseModel.
     */
    public static ButtonResponseModel fromSection(String responseId, ConfigurationSection section) {
        if (section == null) {
            return empty(responseId);
        }

        ConfigurationSection soundSection = section.getConfigurationSection("sound");
        String soundType = "";
        float soundVolume = 1.0F;
        float soundPitch = 1.0F;

        if (soundSection != null) {
            soundType = soundSection.getString("type", "");
            soundVolume = (float) soundSection.getDouble("volume", 1.0);
            soundPitch = (float) soundSection.getDouble("pitch", 1.0);
        }

        List<ParticleData> particles = loadParticles(section);
        List<EffectData> effects = loadEffects(section);

        ConfigurationSection bossbarSection = section.getConfigurationSection("bossbar");
        String bossbarText = "";
        String bossbarColor = "BLUE";
        String bossbarOverlay = "PROGRESS";
        int bossbarTime = 0;
        double bossbarProgress = 1.0;
        List<String> bossbarFlags = List.of();

        if (bossbarSection != null) {
            bossbarText = bossbarSection.getString("text", "");
            bossbarColor = bossbarSection.getString("color", "BLUE");
            bossbarOverlay = bossbarSection.getString("overlay", "PROGRESS");
            bossbarTime = bossbarSection.getInt("time", 0);
            bossbarProgress = bossbarSection.getDouble("progress", 1.0);
            bossbarFlags = bossbarSection.getStringList("flags");
        }

        ConfigurationSection actionbarSection = section.getConfigurationSection("actionbar");
        String actionbarText = "";
        int actionbarDuration = 0;

        if (actionbarSection != null) {
            actionbarText = actionbarSection.getString("text", "");
            actionbarDuration = actionbarSection.getInt("duration", 0);
        }

        ConfigurationSection titleSection = section.getConfigurationSection("title");
        String titleText = "";
        String titleSubtitle = "";
        int titleFadeIn = 10;
        int titleStay = 30;
        int titleFadeOut = 10;

        if (titleSection != null) {
            titleText = titleSection.getString("text", "");
            titleSubtitle = titleSection.getString("subtitle", "");

            ConfigurationSection timingsSection = titleSection.getConfigurationSection("timings");

            if (timingsSection != null) {
                titleFadeIn = timingsSection.getInt("fadeIn", 10);
                titleStay = timingsSection.getInt("stay", 30);
                titleFadeOut = timingsSection.getInt("fadeOut", 10);
            }
        }

        return new ButtonResponseModel(
                responseId,
                soundType,
                soundVolume,
                soundPitch,
                particles,
                effects,
                bossbarText,
                bossbarColor,
                bossbarOverlay,
                bossbarTime,
                bossbarProgress,
                bossbarFlags,
                actionbarText,
                actionbarDuration,
                titleText,
                titleSubtitle,
                titleFadeIn,
                titleStay,
                titleFadeOut
        );
    }

    /**
     * Creates a safe empty response.
     *
     * @param responseId The response key.
     * @return An empty ButtonResponseModel.
     */
    public static ButtonResponseModel empty(String responseId) {
        return new ButtonResponseModel(
                responseId,
                "",
                1.0F,
                1.0F,
                List.of(),
                List.of(),
                "",
                "BLUE",
                "PROGRESS",
                0,
                1.0,
                List.of(),
                "",
                0,
                "",
                "",
                10,
                30,
                10
        );
    }

    private static List<ParticleData> loadParticles(ConfigurationSection section) {
        List<ParticleData> particles = new ArrayList<>();

        for (Map<?, ?> map : section.getMapList("particles")) {
            ParticleData particle = ParticleData.fromMap(map);

            if (particle != null) {
                particles.add(particle);
            }
        }

        return particles;
    }

    private static List<EffectData> loadEffects(ConfigurationSection section) {
        List<EffectData> effects = new ArrayList<>();

        for (Map<?, ?> map : section.getMapList("effects")) {
            EffectData effect = EffectData.fromMap(map);

            if (effect != null) {
                effects.add(effect);
            }
        }

        return effects;
    }

    public String getResponseId() {
        return responseId;
    }

    public String getSoundType() {
        return soundType;
    }

    public float getSoundVolume() {
        return soundVolume;
    }

    public float getSoundPitch() {
        return soundPitch;
    }

    public List<ParticleData> getParticles() {
        return particles;
    }

    public List<EffectData> getEffects() {
        return effects;
    }

    public String getBossbarText() {
        return bossbarText;
    }

    public String getBossbarColor() {
        return bossbarColor;
    }

    public String getBossbarOverlay() {
        return bossbarOverlay;
    }

    public int getBossbarTime() {
        return bossbarTime;
    }

    public double getBossbarProgress() {
        return bossbarProgress;
    }

    public List<String> getBossbarFlags() {
        return bossbarFlags;
    }

    public String getActionbarText() {
        return actionbarText;
    }

    public int getActionbarDuration() {
        return actionbarDuration;
    }

    public String getTitleText() {
        return titleText;
    }

    public String getTitleSubtitle() {
        return titleSubtitle;
    }

    public int getTitleFadeIn() {
        return titleFadeIn;
    }

    public int getTitleStay() {
        return titleStay;
    }

    public int getTitleFadeOut() {
        return titleFadeOut;
    }

    public boolean hasSound() {
        return soundType != null && !soundType.isBlank();
    }

    public boolean hasParticles() {
        return particles != null && !particles.isEmpty();
    }

    public boolean hasEffects() {
        return effects != null && !effects.isEmpty();
    }

    public boolean hasBossbar() {
        return bossbarText != null && !bossbarText.isBlank() && bossbarTime > 0;
    }

    public boolean hasActionbar() {
        return actionbarText != null && !actionbarText.isBlank() && actionbarDuration > 0;
    }

    public boolean hasTitle() {
        boolean hasTitleText = titleText != null && !titleText.isBlank();
        boolean hasSubtitleText = titleSubtitle != null && !titleSubtitle.isBlank();

        return hasTitleText || hasSubtitleText;
    }

    /**
     * ✨	ParticleData
     * Stores one configured particle response entry.
     */
    public static class ParticleData {

        private final String type;
        private final int count;
        private final double offsetX;
        private final double offsetY;
        private final double offsetZ;
        private final double speed;

        public ParticleData(String type, int count, double offsetX, double offsetY, double offsetZ, double speed) {
            this.type = type;
            this.count = count;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.offsetZ = offsetZ;
            this.speed = speed;
        }

        public static ParticleData fromMap(Map<?, ?> map) {
            if (map == null) {
                return null;
            }

            String type = parseString(map.get("type"));

            if (type.isBlank()) {
                return null;
            }

            int count = parseInt(map.get("count"), 1);
            double speed = parseDouble(map.get("speed"));

            double offsetX = 0.0;
            double offsetY = 0.0;
            double offsetZ = 0.0;

            Object offsetObject = map.get("offset");

            if (offsetObject instanceof List<?> offsetList && offsetList.size() >= 3) {
                offsetX = parseDouble(offsetList.get(0));
                offsetY = parseDouble(offsetList.get(1));
                offsetZ = parseDouble(offsetList.get(2));
            } else {
                offsetX = parseDouble(map.get("offsetX"));
                offsetY = parseDouble(map.get("offsetY"));
                offsetZ = parseDouble(map.get("offsetZ"));
            }

            return new ParticleData(type, count, offsetX, offsetY, offsetZ, speed);
        }

        public String getType() {
            return type;
        }

        public int getCount() {
            return count;
        }

        public double getOffsetX() {
            return offsetX;
        }

        public double getOffsetY() {
            return offsetY;
        }

        public double getOffsetZ() {
            return offsetZ;
        }

        public double getSpeed() {
            return speed;
        }
    }

    /**
     * 🧪	EffectData
     * Stores one configured effect response entry.
     */
    public static class EffectData {

        private final String type;
        private final int amplifier;
        private final int duration;

        public EffectData(String type, int amplifier, int duration) {
            this.type = type;
            this.amplifier = amplifier;
            this.duration = duration;
        }

        public static EffectData fromMap(Map<?, ?> map) {
            if (map == null) {
                return null;
            }

            String type = parseString(map.get("type"));

            if (type.isBlank()) {
                return null;
            }

            int amplifier = parseInt(map.get("amplifier"), 0);
            int duration = parseInt(map.get("duration"), 0);

            return new EffectData(type, amplifier, duration);
        }

        public String getType() {
            return type;
        }

        public int getAmplifier() {
            return amplifier;
        }

        public int getDuration() {
            return duration;
        }
    }

    private static String parseString(Object value) {
        if (value == null) {
            return "";
        }

        return String.valueOf(value);
    }

    private static int parseInt(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static double parseDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }

        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception ignored) {
            return 0.0;
        }
    }
}