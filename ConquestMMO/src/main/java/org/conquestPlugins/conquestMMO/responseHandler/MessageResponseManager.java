package org.conquestPlugins.conquestMMO.responseHandler;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.AdminMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.GeneralMessagesFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.messageFiles.UserMessagesFile;
import org.conquestPlugins.conquestMMO.responseHandler.MessageDetailsHandler.*;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.AdminMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.GeneralMessageModels;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.UserMessageModels;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * 📬	MessageResponseManager
 * Central handler for structured YAML messages, components,
 * placeholders, and player-only response details.
 * <p>
 * Handles:
 * - GeneralMessages.yml
 * - UserMessages.yml
 * - AdminMessages.yml
 * <p>
 * One sender supports normal messages and help-page style messages.
 */
public final class MessageResponseManager {

    private static final int COMPONENTS_PER_PAGE = 7;

    private static Component cachedPrefix;

    private MessageResponseManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Sends a structured message with no custom placeholders.
     * <p>
     * Example:
     * MessageResponseManager.send(player, GeneralMessageModels.NO_PERMISSION);
     */
    public static void send(CommandSender sender, Enum<?> model) {
        send(sender, model, Map.of(), 1);
    }

    /**
     * Sends a structured message with custom placeholders.
     * <p>
     * Example:
     * MessageResponseManager.send(player, AdminMessageModels.PLUGIN_RELOADED, Map.of("time", "25ms"));
     */
    public static void send(CommandSender sender, Enum<?> model, Map<String, String> placeholders) {
        send(sender, model, placeholders, 1);
    }

    /**
     * Sends a structured message with custom placeholders and page support.
     * <p>
     * This same method handles both normal messages and help-page style messages.
     */
    public static void send(CommandSender sender, Enum<?> model, Map<String, String> placeholders, int page) {
        if (sender == null || model == null) {
            return;
        }

        MessageContext context = resolveContext(model);

        if (context == null || context.section() == null) {
            return;
        }

        Map<String, String> safePlaceholders = placeholders == null ? Map.of() : placeholders;

        sendTextAndComponents(sender, context, safePlaceholders, page);
        playDetails(sender, context.section(), safePlaceholders);
    }

    /**
     * Sends text lines and YAML components.
     * <p>
     * Normal messages:
     * - Text is sent.
     * - Components are appended to the last non-empty text line.
     * <p>
     * Help-style messages:
     * - Text header is sent.
     * - Components are sent as separate paginated lines.
     */
    private static void sendTextAndComponents(
            CommandSender sender,
            MessageContext context,
            Map<String, String> placeholders,
            int requestedPage
    ) {
        ConfigurationSection section = context.section();

        List<String> textLines = section.getStringList("text");
        List<Map<?, ?>> visibleComponents = getVisibleComponents(sender, section);

        boolean helpStyle = isHelpStyle(context.path(), textLines, visibleComponents);

        if (helpStyle) {
            sendHelpStyleMessage(sender, section, textLines, visibleComponents, placeholders, requestedPage);
            return;
        }

        sendNormalMessage(sender, section, textLines, visibleComponents, placeholders);
    }

    /**
     * Sends a normal message.
     * <p>
     * Components are appended to the final non-empty text line so normal messages
     * can still include buttons like [Open Help].
     */
    private static void sendNormalMessage(
            CommandSender sender,
            ConfigurationSection section,
            List<String> textLines,
            List<Map<?, ?>> visibleComponents,
            Map<String, String> placeholders
    ) {
        Player player = asPlayer(sender);
        boolean usePrefix = section.getBoolean("prefix", true);

        if (textLines.isEmpty() && visibleComponents.isEmpty()) {
            return;
        }

        int lastNonEmptyLine = findLastNonEmptyLine(textLines);

        if (textLines.isEmpty()) {
            Component componentLine = buildComponentLine(player, visibleComponents, placeholders);

            if (!isEmpty(componentLine)) {
                sender.sendMessage(applyPrefix(componentLine, usePrefix));
            }

            return;
        }

        for (int index = 0; index < textLines.size(); index++) {
            String rawLine = textLines.get(index);

            if (rawLine == null || rawLine.isBlank()) {
                sender.sendMessage(Component.empty());
                continue;
            }

            Component line = buildInteractiveLine(player, section, rawLine, placeholders);

            if (index == lastNonEmptyLine && !visibleComponents.isEmpty()) {
                Component componentLine = buildComponentLine(player, visibleComponents, placeholders);

                if (!isEmpty(componentLine)) {
                    line = line.append(Component.space()).append(componentLine);
                }
            }

            sender.sendMessage(applyPrefix(line, usePrefix));
        }
    }

    /**
     * Sends a help-style message.
     * <p>
     * Components are filtered by permission and paginated.
     */
    private static void sendHelpStyleMessage(
            CommandSender sender,
            ConfigurationSection section,
            List<String> textLines,
            List<Map<?, ?>> visibleComponents,
            Map<String, String> placeholders,
            int requestedPage
    ) {
        Player player = asPlayer(sender);
        boolean usePrefix = section.getBoolean("prefix", true);

        int maxPage = Math.max(1, (int) Math.ceil(visibleComponents.size() / (double) COMPONENTS_PER_PAGE));
        int page = Math.max(1, Math.min(requestedPage, maxPage));

        Map<String, String> pagePlaceholders = withPagePlaceholders(placeholders, page, maxPage);

        int start = Math.min((page - 1) * COMPONENTS_PER_PAGE, visibleComponents.size());
        int end = Math.min(start + COMPONENTS_PER_PAGE, visibleComponents.size());

        List<Map<?, ?>> pageComponents = visibleComponents.subList(start, end);

        int headerLine = findLastNonEmptyLine(textLines);

        for (int index = 0; index < textLines.size(); index++) {
            String rawLine = textLines.get(index);

            if (rawLine == null || rawLine.isBlank()) {
                sender.sendMessage(Component.empty());
                continue;
            }

            String lineText = rawLine;

            if (index == headerLine && maxPage > 1) {
                lineText += " <gray>(Page " + page + "/" + maxPage + ")";
            }

            Component line = buildInteractiveLine(player, section, lineText, pagePlaceholders);
            sender.sendMessage(applyPrefix(line, usePrefix));
        }

        for (Map<?, ?> rawComponent : pageComponents) {
            Component component = ComponentSerializerManager.deserializeComponent(rawComponent, player, pagePlaceholders);

            if (!isEmpty(component)) {
                sender.sendMessage(applyPrefix(component, usePrefix));
            }
        }

        if (!pageComponents.isEmpty()) {
            sender.sendMessage(Component.empty());
        }
    }

    /**
     * Builds one normal text line with top-level hover/click from the message section.
     */
    private static Component buildInteractiveLine(
            Player player,
            ConfigurationSection section,
            String rawLine,
            Map<String, String> placeholders
    ) {
        Map<String, String> rawComponent = new HashMap<>();

        rawComponent.put("text", rawLine);
        rawComponent.put("hover", section.getString("hover", ""));
        rawComponent.put("click", section.getString("click", ""));
        rawComponent.put("clickType", section.getString("clickType", "NONE"));

        return ComponentSerializerManager.deserializeComponent(rawComponent, player, placeholders);
    }

    /**
     * Builds a single inline component line from YAML components.
     */
    private static Component buildComponentLine(
            Player player,
            List<Map<?, ?>> visibleComponents,
            Map<String, String> placeholders
    ) {
        Component line = Component.empty();

        for (Map<?, ?> rawComponent : visibleComponents) {
            Component component = ComponentSerializerManager.deserializeComponent(rawComponent, player, placeholders);

            if (isEmpty(component)) {
                continue;
            }

            if (!isEmpty(line)) {
                line = line.append(Component.space());
            }

            line = line.append(component);
        }

        return line;
    }

    /**
     * Filters components by their optional permission field.
     */
    private static List<Map<?, ?>> getVisibleComponents(CommandSender sender, ConfigurationSection section) {
        List<Map<?, ?>> rawComponents = section.getMapList("components");
        List<Map<?, ?>> visibleComponents = new ArrayList<>();

        for (Map<?, ?> rawComponent : rawComponents) {
            String permission = getRawString(rawComponent);

            if (permission.isBlank() || sender.hasPermission(permission)) {
                visibleComponents.add(rawComponent);
            }
        }

        return visibleComponents;
    }

    /**
     * Determines if a message should be treated like a help page.
     */
    private static boolean isHelpStyle(String path, List<String> textLines, List<Map<?, ?>> visibleComponents) {
        if (path != null && path.toLowerCase().endsWith("-help")) {
            return true;
        }

        return textLines.size() > 1 && !visibleComponents.isEmpty();
    }

    /**
     * Plays player-only response details.
     */
    private static void playDetails(CommandSender sender, ConfigurationSection section, Map<String, String> placeholders) {
        if (!(sender instanceof Player player)) {
            return;
        }

        SoundResponseManager.send(player, section);
        ParticleResponseManager.send(player, section, placeholders);
        BossBarResponseManager.send(player, section, placeholders);
        ActionBarResponseManager.send(player, section, placeholders);
        EffectResponseManager.send(player, section, placeholders);
        TitleResponseManager.send(player, section, placeholders);
    }

    /**
     * Resolves any supported message enum to its config section.
     */
    private static MessageContext resolveContext(Enum<?> model) {
        if (model instanceof GeneralMessageModels generalModel) {
            String path = generalModel.getPath();
            ConfigurationSection section = GeneralMessagesFile.getSection(path);

            if (section == null) {
                log().warning("⚠️\tMissing general message section: " + path);
            }

            return new MessageContext(path, section);
        }

        if (model instanceof UserMessageModels userModel) {
            String path = userModel.getPath();
            ConfigurationSection section = UserMessagesFile.getSection(path);

            if (section == null) {
                log().warning("⚠️\tMissing user message section: " + path);
            }

            return new MessageContext(path, section);
        }

        if (model instanceof AdminMessageModels adminModel) {
            String path = adminModel.getPath();
            ConfigurationSection section = AdminMessagesFile.getSection(path);

            if (section == null) {
                log().warning("⚠️\tMissing admin message section: " + path);
            }

            return new MessageContext(path, section);
        }

        log().warning("⚠️\tUnsupported message model enum: " + model.getClass().getName());
        return null;
    }

    /**
     * Adds page placeholders without mutating the caller's map.
     */
    private static Map<String, String> withPagePlaceholders(Map<String, String> placeholders, int page, int maxPage) {
        Map<String, String> merged = new HashMap<>();

        if (placeholders != null) {
            merged.putAll(placeholders);
        }

        merged.put("page", String.valueOf(page));
        merged.put("max", String.valueOf(maxPage));
        merged.put("max_page", String.valueOf(maxPage));

        return Map.copyOf(merged);
    }

    /**
     * Applies the plugin prefix if enabled.
     */
    private static Component applyPrefix(Component component, boolean usePrefix) {
        if (!usePrefix || isEmpty(component)) {
            return component;
        }

        return getPrefixComponent().append(component);
    }

    /**
     * Gets the cached prefix component from config.yml.
     */
    private static Component getPrefixComponent() {
        if (cachedPrefix == null) {
            cachedPrefix = ComponentSerializerManager.format(null, ConfigFile.getChatPrefix(), Map.of());
        }

        return cachedPrefix;
    }

    /**
     * Clears cached formatting.
     * Call this after config reloads.
     */
    public static void resetCache() {
        cachedPrefix = null;
    }

    /**
     * Clears all active visual response tasks.
     * Call this on plugin disable or hard reload.
     */
    public static void clearActiveResponses() {
        BossBarResponseManager.clearAll();
        ActionBarResponseManager.clearAll();
    }

    /**
     * Cleans up cached message data and active visual response tasks.
     *
     * Safe to call from:
     * - plugin reload
     * - plugin disable
     */
    public static void cleanup() {
        resetCache();
        clearActiveResponses();
    }

    private static int findLastNonEmptyLine(List<String> lines) {
        for (int index = lines.size() - 1; index >= 0; index--) {
            String line = lines.get(index);

            if (line != null && !line.isBlank()) {
                return index;
            }
        }

        return -1;
    }

    private static boolean isEmpty(Component component) {
        return component == null || Component.empty().equals(component);
    }

    private static Player asPlayer(CommandSender sender) {
        return sender instanceof Player player ? player : null;
    }

    private static String getRawString(Map<?, ?> map) {
        if (map == null) {
            return "";
        }

        Object value = map.get("permission");
        return value == null ? "" : String.valueOf(value);
    }

    private static Logger log() {
        return ConquestMMO.getInstance().getLogger();
    }

    private record MessageContext(String path, ConfigurationSection section) {}
}