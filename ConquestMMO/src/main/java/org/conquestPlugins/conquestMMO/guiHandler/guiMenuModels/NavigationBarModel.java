package org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels.ButtonResponseModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ⏮️	NavigationBarModel
 * Stores the configured navigation bar for a GUI menu.
 * <p>
 * Navigation button slots are row-relative.
 * Runtime converts them to absolute inventory slots using:
 * absolute slot = ((rows - 1) * 9) + slot
 */
public class NavigationBarModel {

    private final boolean enabled;
    private final Map<String, NavigationButtonModel> buttons;

    public NavigationBarModel(boolean enabled, Map<String, NavigationButtonModel> buttons) {
        this.enabled = enabled;
        this.buttons = buttons;
    }

    /**
     * Builds a navigation bar model from menu.navigation.
     *
     * @param section   The menu.navigation configuration section.
     * @param responses Loaded reusable response models.
     * @return A loaded NavigationBarModel.
     */
    public static NavigationBarModel fromSection(ConfigurationSection section, Map<String, ButtonResponseModel> responses) {
        if (section == null) {
            return disabled();
        }

        boolean enabled = section.getBoolean("enabled", true);
        Map<String, NavigationButtonModel> buttons = new LinkedHashMap<>();

        if (!enabled) {
            return new NavigationBarModel(false, buttons);
        }

        for (String navigationId : section.getKeys(false)) {
            if ("enabled".equalsIgnoreCase(navigationId)) {
                continue;
            }

            ConfigurationSection buttonSection = section.getConfigurationSection(navigationId);

            if (buttonSection == null) {
                continue;
            }

            NavigationButtonModel button = NavigationButtonModel.fromSection(navigationId, buttonSection, responses);

            if (button != null && button.isEnabled()) {
                buttons.put(navigationId, button);
            }
        }

        return new NavigationBarModel(true, buttons);
    }

    /**
     * Creates a disabled navigation bar.
     *
     * @return A disabled NavigationBarModel.
     */
    public static NavigationBarModel disabled() {
        return new NavigationBarModel(false, Map.of());
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Map<String, NavigationButtonModel> getButtons() {
        return buttons;
    }

    public NavigationButtonModel getButton(String navigationId) {
        if (navigationId == null || navigationId.isBlank()) {
            return null;
        }

        return buttons.get(navigationId);
    }

    public boolean hasButton(String navigationId) {
        return getButton(navigationId) != null;
    }

    public boolean hasButtons() {
        return buttons != null && !buttons.isEmpty();
    }

    /**
     * ⏮️	NavigationButtonModel
     * Stores one configured navigation button.
     */
    public static class NavigationButtonModel {

        private final String navigationId;
        private final boolean enabled;

        private final String responseType;
        private final ButtonResponseModel response;

        private final int slot;

        private final Material material;
        private final int amount;
        private final String name;
        private final List<String> lore;
        private final boolean enchanted;
        private final Map<String, Object> customData;

        public NavigationButtonModel(
                String navigationId,
                boolean enabled,
                String responseType,
                ButtonResponseModel response,
                int slot,
                Material material,
                int amount,
                String name,
                List<String> lore,
                boolean enchanted,
                Map<String, Object> customData
        ) {
            this.navigationId = navigationId;
            this.enabled = enabled;

            this.responseType = responseType;
            this.response = response;

            this.slot = slot;

            this.material = material;
            this.amount = amount;
            this.name = name;
            this.lore = lore;
            this.enchanted = enchanted;
            this.customData = customData;
        }

        /**
         * Builds a navigation button from menu.navigation.<navigationId>.
         *
         * @param navigationId The config key for this navigation button.
         * @param section      The navigation button configuration section.
         * @param responses    Loaded reusable response models.
         * @return A loaded NavigationButtonModel.
         */
        public static NavigationButtonModel fromSection(
                String navigationId,
                ConfigurationSection section,
                Map<String, ButtonResponseModel> responses
        ) {
            if (section == null) {
                return null;
            }

            boolean enabled = section.getBoolean("enabled", true);

            String responseType = section.getString("responseType", navigationId);
            ButtonResponseModel response = resolveResponse(responseType, responses);

            int slot = clampNavigationSlot(section.getInt("slot", -1));

            Material material = parseMaterial(section.getString("material", "BARRIER"));
            int amount = clampAmount(section.getInt("amount", 1));

            String name = section.getString("name", "<gray>");
            List<String> lore = section.getStringList("lore");
            boolean enchanted = section.getBoolean("enchanted", false);

            Map<String, Object> customData = loadCustomData(section.getConfigurationSection("customData"));

            return new NavigationButtonModel(
                    navigationId,
                    enabled,
                    responseType,
                    response,
                    slot,
                    material,
                    amount,
                    name,
                    lore,
                    enchanted,
                    customData
            );
        }

        private static ButtonResponseModel resolveResponse(String responseType, Map<String, ButtonResponseModel> responses) {
            if (responseType == null || responseType.isBlank()) {
                return ButtonResponseModel.empty("");
            }

            if (responses == null) {
                return ButtonResponseModel.empty(responseType);
            }

            ButtonResponseModel response = responses.get(responseType);

            if (response == null) {
                return ButtonResponseModel.empty(responseType);
            }

            return response;
        }

        private static int clampNavigationSlot(int slot) {
            if (slot < 0) {
                return 0;
            }

            return Math.min(slot, 8);
        }

        private static Material parseMaterial(String materialName) {
            if (materialName == null || materialName.isBlank()) {
                return Material.BARRIER;
            }

            Material material = Material.matchMaterial(materialName.toUpperCase());

            return Objects.requireNonNullElse(material, Material.BARRIER);

        }

        private static int clampAmount(int amount) {
            if (amount < 1) {
                return 1;
            }

            return Math.min(amount, 64);
        }

        private static Map<String, Object> loadCustomData(ConfigurationSection section) {
            if (section == null) {
                return Map.of();
            }

            return new LinkedHashMap<>(section.getValues(false));
        }

        public String getNavigationId() {
            return navigationId;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public String getResponseType() {
            return responseType;
        }

        public ButtonResponseModel getResponse() {
            return response;
        }

        /**
         * Gets the configured row-relative navigation slot.
         *
         * @return A value from 0 to 8.
         */
        public int getSlot() {
            return slot;
        }

        /**
         * Converts the row-relative slot to an absolute inventory slot.
         *
         * @param rows The menu row count.
         * @return The absolute inventory slot.
         */
        public int getAbsoluteSlot(int rows) {
            int clampedRows = Math.max(1, Math.min(6, rows));
            return ((clampedRows - 1) * 9) + slot;
        }

        public Material getMaterial() {
            return material;
        }

        public int getAmount() {
            return amount;
        }

        public String getName() {
            return name;
        }

        public List<String> getLore() {
            return lore;
        }

        public boolean isEnchanted() {
            return enchanted;
        }

        public Map<String, Object> getCustomData() {
            return customData;
        }

        public boolean hasResponse() {
            return response != null;
        }

        public boolean hasLore() {
            return lore != null && !lore.isEmpty();
        }

        public boolean hasCustomData() {
            return customData != null && !customData.isEmpty();
        }
    }
}