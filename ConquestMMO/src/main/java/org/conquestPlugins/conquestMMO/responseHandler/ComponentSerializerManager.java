package org.conquestPlugins.conquestMMO.responseHandler;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.integrationFiles.PlaceHolderAPIManager;

import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🧱	ComponentSerializerManager
 * Builds formatted, hoverable, and clickable Adventure components
 * from raw message strings and YAML component maps.
 */
public final class ComponentSerializerManager {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private ComponentSerializerManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Parses a raw MiniMessage string with PlaceholderAPI and custom placeholders.
     * <p>
     * Custom placeholders use:
     * {key}
     * <p>
     * Example:
     * {player}
     * {amount}
     * {cooldown}
     *
     * @param player       player used for PlaceholderAPI parsing, may be null
     * @param rawText      raw MiniMessage text
     * @param placeholders custom placeholders to apply
     * @return parsed Adventure Component
     */
    public static Component format(Player player, String rawText, Map<String, String> placeholders) {
        if (rawText == null || rawText.isEmpty()) {
            return Component.empty();
        }

        String parsed = applyPlaceholders(player, rawText, placeholders);

        try {
            return MINI_MESSAGE.deserialize(parsed);
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to parse MiniMessage text: " + rawText, e);
            return Component.text(parsed);
        }
    }

    /**
     * Parses a raw MiniMessage string with no custom placeholders.
     */
    public static Component format(Player player, String rawText) {
        return format(player, rawText, Map.of());
    }

    /**
     * Applies custom placeholders first, then PlaceholderAPI placeholders.
     * <p>
     * This returns plain text/string output and does not deserialize MiniMessage.
     */
    public static String applyPlaceholders(Player player, String rawText, Map<String, String> placeholders) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }

        String parsed = PlaceHolderAPIManager.PlaceholderSet.applyToStatic(rawText, placeholders);
        return PlaceHolderAPIManager.parsePlaceholders(player, parsed);
    }

    /**
     * Deserializes one clickable/hoverable component from a YAML map.
     * <p>
     * Expected YAML:
     * components:
     *   - text: "<aqua>[Open Help]</aqua>"
     *     hover: "<gray>Click to suggest the help command.</gray>"
     *     click: "/conquestmmo help"
     *     clickType: "SUGGEST_COMMAND"
     *     permission: "conquestmmo.user.help"
     * <p>
     * Note:
     * Permission filtering is handled later by MessageResponseManager.
     *
     * @param raw          raw YAML map
     * @param player       player used for PlaceholderAPI parsing, may be null
     * @param placeholders custom placeholders to apply
     * @return fully built Adventure Component
     */
    public static Component deserializeComponent(Map<?, ?> raw, Player player, Map<String, String> placeholders) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }

        String text = getString(raw, "text");
        String hover = getString(raw, "hover");
        String click = getString(raw, "click");
        String clickType = getString(raw, "clickType", "NONE");

        Component component = format(player, text, placeholders);

        if (!hover.isBlank()) {
            Component hoverComponent = format(player, hover, placeholders);
            component = component.hoverEvent(HoverEvent.showText(hoverComponent));
        }

        if (!click.isBlank() && !clickType.equalsIgnoreCase("NONE")) {
            String parsedClick = applyPlaceholders(player, click, placeholders);
            component = applyClickEvent(component, clickType, parsedClick);
        }

        return component;
    }

    /**
     * Applies a click event to a component.
     */
    private static Component applyClickEvent(Component component, String clickType, String clickValue) {
        if (component == null || clickValue == null || clickValue.isBlank()) {
            return component == null ? Component.empty() : component;
        }

        String normalizedType = normalizeClickType(clickType);

        try {
            return switch (normalizedType) {
                case "RUN_COMMAND" -> component.clickEvent(ClickEvent.runCommand(clickValue));
                case "SUGGEST_COMMAND" -> component.clickEvent(ClickEvent.suggestCommand(clickValue));
                case "OPEN_URL" -> component.clickEvent(ClickEvent.openUrl(clickValue));
                case "COPY_TO_CLIPBOARD" -> component.clickEvent(ClickEvent.copyToClipboard(clickValue));
                default -> component;
            };
        } catch (Exception e) {
            log().log(Level.WARNING, "⚠️\tFailed to apply click event: " + clickType + " -> " + clickValue, e);
            return component;
        }
    }

    /**
     * Normalizes click type values from config.
     */
    private static String normalizeClickType(String clickType) {
        if (clickType == null || clickType.isBlank()) {
            return "NONE";
        }

        return clickType
                .trim()
                .toUpperCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');
    }

    private static String getString(Map<?, ?> map, String key) {
        return getString(map, key, "");
    }

    private static String getString(Map<?, ?> map, String key, String defaultValue) {
        if (map == null || key == null) {
            return defaultValue;
        }

        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }
}