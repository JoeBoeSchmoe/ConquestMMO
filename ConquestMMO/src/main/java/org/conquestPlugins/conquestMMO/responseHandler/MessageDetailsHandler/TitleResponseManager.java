package org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.responseHandler.ComponentSerializerManager;

import java.time.Duration;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🎬	TitleResponseManager
 * Handles sending title and subtitle messages from structured response sections.
 */
public final class TitleResponseManager {

    private static final Logger log = ConquestMMO.getInstance().getLogger();
    private static final PlainTextComponentSerializer PLAIN_TEXT = PlainTextComponentSerializer.plainText();

    private TitleResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Sends a title to the player if defined in the message section.
     * <p>
     * Expected YAML:
     * title:
     *   text: "<gold><bold>Example Title</bold></gold>"
     *   subtitle: "<gray>Example subtitle."
     *   timings: { fadeIn: 10, stay: 40, fadeOut: 20 }
     * <p>
     * Optional YAML:
     * title:
     *   clear: true
     *
     * @param player       player to send title to
     * @param section      message config section containing title data
     * @param placeholders custom placeholders to apply
     */
    public static void send(Player player, ConfigurationSection section, Map<String, String> placeholders) {
        if (player == null || section == null) {
            return;
        }

        ConfigurationSection titleSection = section.getConfigurationSection("title");

        if (titleSection == null) {
            return;
        }

        String rawTitle = titleSection.getString("text", "").trim();
        String rawSubtitle = titleSection.getString("subtitle", "").trim();

        if (rawTitle.isEmpty() && rawSubtitle.isEmpty()) {
            return;
        }

        try {
            Component title = rawTitle.isEmpty()
                    ? Component.empty()
                    : ComponentSerializerManager.format(player, rawTitle, placeholders);

            Component subtitle = rawSubtitle.isEmpty()
                    ? Component.empty()
                    : ComponentSerializerManager.format(player, rawSubtitle, placeholders);

            if (isEmpty(title) && isEmpty(subtitle)) {
                return;
            }

            int fadeIn = getTiming(titleSection, "fadeIn", 10);
            int stay = getTiming(titleSection, "stay", 40);
            int fadeOut = getTiming(titleSection, "fadeOut", 20);

            boolean clearBeforeShow = titleSection.getBoolean("clear", true);

            if (clearBeforeShow) {
                player.clearTitle();
            }

            player.showTitle(Title.title(
                    title,
                    subtitle,
                    Title.Times.times(
                            ticksToDuration(fadeIn),
                            ticksToDuration(stay),
                            ticksToDuration(fadeOut)
                    )
            ));
        } catch (Exception e) {
            log.log(Level.WARNING, "⚠️\tFailed to send title to player " + player.getName() + ".", e);
        }
    }

    /**
     * Reads timing values from title.timings.
     */
    private static int getTiming(ConfigurationSection titleSection, String key, int defaultValue) {
        ConfigurationSection timingsSection = titleSection.getConfigurationSection("timings");

        if (timingsSection == null) {
            return Math.max(0, defaultValue);
        }

        return Math.max(0, timingsSection.getInt(key, defaultValue));
    }

    /**
     * Converts Minecraft ticks to Java Duration.
     */
    private static Duration ticksToDuration(int ticks) {
        return Duration.ofMillis(ticks * 50L);
    }

    /**
     * Checks whether a Component has no visible plain text.
     */
    private static boolean isEmpty(Component component) {
        return component == null
                || Component.empty().equals(component)
                || PLAIN_TEXT.serialize(component).isBlank();
    }
}