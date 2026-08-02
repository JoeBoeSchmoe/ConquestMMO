package org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels.ButtonResponseModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 🔳	FillerItemModel
 * Stores the configured background filler item for a GUI menu.
 * <p>
 * The filler item is used to fill empty GUI slots and can also
 * hold its own resolved button response for filler-click feedback.
 */
public class FillerItemModel {

    private final String responseType;
    private final ButtonResponseModel response;

    private final Material material;
    private final int amount;
    private final String name;
    private final List<String> lore;
    private final boolean enchanted;
    private final Map<String, Object> customData;

    public FillerItemModel(
            String responseType,
            ButtonResponseModel response,
            Material material,
            int amount,
            String name,
            List<String> lore,
            boolean enchanted,
            Map<String, Object> customData
    ) {
        this.responseType = responseType;
        this.response = response;
        this.material = material;
        this.amount = amount;
        this.name = name;
        this.lore = lore;
        this.enchanted = enchanted;
        this.customData = customData;
    }

    /**
     * Builds a filler item model from menu.filler-item.
     *
     * @param section  The menu.filler-item configuration section.
     * @param response The already-resolved response model.
     * @return A loaded FillerItemModel.
     */
    public static FillerItemModel fromSection(ConfigurationSection section, ButtonResponseModel response) {
        if (section == null) {
            return fallback(response);
        }

        String responseType = section.getString("responseType", "filler");

        Material material = parseMaterial(section.getString("material", "GRAY_STAINED_GLASS_PANE"));
        int amount = clampAmount(section.getInt("amount", 1));

        String name = section.getString("name", "<gray>");
        List<String> lore = section.getStringList("lore");
        boolean enchanted = section.getBoolean("enchanted", false);

        Map<String, Object> customData = loadCustomData(section.getConfigurationSection("customData"));

        ButtonResponseModel resolvedResponse = response;

        if (resolvedResponse == null) {
            resolvedResponse = ButtonResponseModel.empty(responseType);
        }

        return new FillerItemModel(
                responseType,
                resolvedResponse,
                material,
                amount,
                name,
                lore,
                enchanted,
                customData
        );
    }

    /**
     * Creates a safe fallback filler item.
     *
     * @param response The resolved response model, if available.
     * @return A fallback FillerItemModel.
     */
    public static FillerItemModel fallback(ButtonResponseModel response) {
        ButtonResponseModel resolvedResponse = response;

        if (resolvedResponse == null) {
            resolvedResponse = ButtonResponseModel.empty("filler");
        }

        return new FillerItemModel(
                "filler",
                resolvedResponse,
                Material.GRAY_STAINED_GLASS_PANE,
                1,
                "<gray>",
                List.of(),
                false,
                Map.of()
        );
    }

    private static Material parseMaterial(String materialName) {
        if (materialName == null || materialName.isBlank()) {
            return Material.GRAY_STAINED_GLASS_PANE;
        }

        Material material = Material.matchMaterial(materialName.toUpperCase());

        if (material == null) {
            return Material.GRAY_STAINED_GLASS_PANE;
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

    public String getResponseType() {
        return responseType;
    }

    public ButtonResponseModel getResponse() {
        return response;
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