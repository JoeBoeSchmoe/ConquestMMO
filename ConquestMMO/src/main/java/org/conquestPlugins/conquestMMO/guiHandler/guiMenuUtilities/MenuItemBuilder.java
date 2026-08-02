package org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.ButtonModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.FillerItemModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.NavigationBarModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 🧱	MenuItemBuilder
 * Utility class for converting GUI menu models into Bukkit ItemStacks.
 * <p>
 * This class only builds visual menu items.
 * It does not:
 * - Open menus
 * - Register slots
 * - Handle clicks
 * - Play responses
 * - Apply permission logic
 */
public final class MenuItemBuilder {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private MenuItemBuilder() {
        // Utility class — prevent instantiation
    }

    /**
     * Builds a filler ItemStack.
     *
     * @param model The filler item model.
     * @return A built ItemStack.
     */
    public static ItemStack fromFiller(FillerItemModel model) {
        if (model == null) {
            return fallbackItem();
        }

        return build(
                model.getMaterial(),
                model.getAmount(),
                model.getName(),
                model.getLore(),
                model.isEnchanted(),
                model.getCustomData()
        );
    }

    /**
     * Builds a normal button ItemStack.
     *
     * @param model The button model.
     * @return A built ItemStack.
     */
    public static ItemStack fromButton(ButtonModel model) {
        if (model == null) {
            return fallbackItem();
        }

        return build(
                model.getMaterial(),
                model.getAmount(),
                model.getName(),
                model.getLore(),
                model.isEnchanted(),
                model.getCustomData()
        );
    }

    /**
     * Builds a navigation button ItemStack.
     *
     * @param model The navigation button model.
     * @return A built ItemStack.
     */
    public static ItemStack fromNavigationButton(NavigationBarModel.NavigationButtonModel model) {
        if (model == null) {
            return fallbackItem();
        }

        return build(
                model.getMaterial(),
                model.getAmount(),
                model.getName(),
                model.getLore(),
                model.isEnchanted(),
                model.getCustomData()
        );
    }

    /**
     * Builds a Bukkit ItemStack from shared GUI item data.
     *
     * @param material   The item material.
     * @param amount     The item amount.
     * @param name       The MiniMessage display name.
     * @param lore       The MiniMessage lore lines.
     * @param enchanted  Whether to apply glow.
     * @param customData Custom item data, currently supports CustomModelData.
     * @return A built ItemStack.
     */
    public static ItemStack build(
            Material material,
            int amount,
            String name,
            List<String> lore,
            boolean enchanted,
            Map<String, Object> customData
    ) {
        Material safeMaterial = sanitizeMaterial(material);
        int safeAmount = sanitizeAmount(amount);

        ItemStack itemStack = new ItemStack(safeMaterial, safeAmount);
        ItemMeta meta = itemStack.getItemMeta();

        if (meta == null) {
            return itemStack;
        }

        applyName(meta, name);
        applyLore(meta, lore);
        applyGlow(meta, enchanted);
        applyCustomData(meta, customData);

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    /**
     * Creates a safe fallback item for malformed menu data.
     *
     * @return A fallback ItemStack.
     */
    public static ItemStack fallbackItem() {
        return build(
                Material.BARRIER,
                1,
                "<red>Invalid GUI Item",
                List.of("<gray>This item failed to load."),
                false,
                Map.of()
        );
    }

    private static void applyName(ItemMeta meta, String name) {
        if (name == null) {
            return;
        }

        Component displayName = MINI_MESSAGE.deserialize(name);
        meta.displayName(displayName);
    }

    private static void applyLore(ItemMeta meta, List<String> lore) {
        if (lore == null || lore.isEmpty()) {
            meta.lore(List.of());
            return;
        }

        List<Component> renderedLore = new ArrayList<>();

        for (String line : lore) {
            if (line == null) {
                continue;
            }

            renderedLore.add(MINI_MESSAGE.deserialize(line));
        }

        meta.lore(renderedLore);
    }

    private static void applyGlow(ItemMeta meta, boolean enchanted) {
        if (!enchanted) {
            return;
        }

        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
    }

    private static void applyCustomData(ItemMeta meta, Map<String, Object> customData) {
        if (customData == null || customData.isEmpty()) {
            return;
        }

        Object customModelData = firstPresent(
                customData,
                "CustomModelData",
                "customModelData",
                "custom-model-data",
                "custom_model_data"
        );

        Integer parsedCustomModelData = parseInteger(customModelData);

        if (parsedCustomModelData != null && parsedCustomModelData > 0) {
            meta.setCustomModelData(parsedCustomModelData);
        }
    }

    private static Object firstPresent(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }

        return null;
    }

    private static Integer parseInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        if (value == null) {
            return null;
        }

        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Material sanitizeMaterial(Material material) {
        if (material == null || material == Material.AIR) {
            return Material.BARRIER;
        }

        return material;
    }

    private static int sanitizeAmount(int amount) {
        if (amount < 1) {
            return 1;
        }

        return Math.min(amount, 64);
    }
}