package org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels.ButtonResponseModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 🧪	ButtonModel
 * Stores one configured normal GUI button.
 * <p>
 * Normal button slots are absolute inventory slots.
 * Unlike navigation buttons, normal buttons may use permission checks.
 */
public class ButtonModel {

    private final String buttonId;
    private final boolean enabled;
    private final String permission;

    private final String responseType;
    private final ButtonResponseModel response;

    private final String noPermissionResponseType;
    private final ButtonResponseModel noPermissionResponse;

    private final int slot;

    private final Material material;
    private final int amount;
    private final String name;
    private final List<String> lore;
    private final boolean enchanted;
    private final Map<String, Object> customData;

    public ButtonModel(
            String buttonId,
            boolean enabled,
            String permission,
            String responseType,
            ButtonResponseModel response,
            String noPermissionResponseType,
            ButtonResponseModel noPermissionResponse,
            int slot,
            Material material,
            int amount,
            String name,
            List<String> lore,
            boolean enchanted,
            Map<String, Object> customData
    ) {
        this.buttonId = buttonId;
        this.enabled = enabled;
        this.permission = permission;

        this.responseType = responseType;
        this.response = response;

        this.noPermissionResponseType = noPermissionResponseType;
        this.noPermissionResponse = noPermissionResponse;

        this.slot = slot;

        this.material = material;
        this.amount = amount;
        this.name = name;
        this.lore = lore;
        this.enchanted = enchanted;
        this.customData = customData;
    }

    /**
     * Builds a button model from menu.buttons.<buttonId>.
     *
     * @param buttonId  The config key for this button.
     * @param section   The button configuration section.
     * @param responses Loaded reusable response models.
     * @return A loaded ButtonModel.
     */
    public static ButtonModel fromSection(
            String buttonId,
            ConfigurationSection section,
            Map<String, ButtonResponseModel> responses
    ) {
        if (section == null) {
            return null;
        }

        boolean enabled = section.getBoolean("enabled", true);
        String permission = section.getString("permission", "");

        String responseType = section.getString("responseType", buttonId);
        ButtonResponseModel response = resolveResponse(responseType, responses);

        String noPermissionResponseType = section.getString("noPermissionResponseType", "no-permission");
        ButtonResponseModel noPermissionResponse = resolveResponse(noPermissionResponseType, responses);

        int slot = Math.max(0, section.getInt("slot", 0));

        Material material = parseMaterial(section.getString("material", "PAPER"));
        int amount = clampAmount(section.getInt("amount", 1));

        String name = section.getString("name", "<gray>");
        List<String> lore = section.getStringList("lore");
        boolean enchanted = section.getBoolean("enchanted", false);

        Map<String, Object> customData = loadCustomData(section.getConfigurationSection("customData"));

        return new ButtonModel(
                buttonId,
                enabled,
                permission,
                responseType,
                response,
                noPermissionResponseType,
                noPermissionResponse,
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

    private static Material parseMaterial(String materialName) {
        if (materialName == null || materialName.isBlank()) {
            return Material.PAPER;
        }

        Material material = Material.matchMaterial(materialName.toUpperCase());

        if (material == null) {
            return Material.PAPER;
        }

        return material;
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

    public String getButtonId() {
        return buttonId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getPermission() {
        return permission;
    }

    public String getResponseType() {
        return responseType;
    }

    public ButtonResponseModel getResponse() {
        return response;
    }

    public String getNoPermissionResponseType() {
        return noPermissionResponseType;
    }

    public ButtonResponseModel getNoPermissionResponse() {
        return noPermissionResponse;
    }

    /**
     * Gets the configured absolute inventory slot.
     *
     * @return The absolute inventory slot.
     */
    public int getSlot() {
        return slot;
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

    public boolean hasPermissionRequirement() {
        return permission != null && !permission.isBlank();
    }

    public boolean hasResponse() {
        return response != null;
    }

    public boolean hasNoPermissionResponse() {
        return noPermissionResponse != null;
    }

    public boolean hasLore() {
        return lore != null && !lore.isEmpty();
    }

    public boolean hasCustomData() {
        return customData != null && !customData.isEmpty();
    }
}