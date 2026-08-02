package org.conquestPlugins.conquestMMO.guiHandler.guiMenuManagers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.guiFiles.GUIExampleFile;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.ButtonModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.FillerItemModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.MenuHolderModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.NavigationBarModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.guiMenuSubmodels.ButtonResponseModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities.FillerItemParser;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities.GUIResponseManager;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities.MenuItemBuilder;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * 🧩	GUIExampleManager
 * Builds and opens the example GUI menu.
 * <p>
 * Responsibilities:
 * - Load GUIExample.yml sections into menu models
 * - Build the Bukkit inventory
 * - Register button, navigation, and filler slots
 * - Resolve safe slot placement
 * - Open the menu for the player
 * - Send the configured open response
 * <p>
 * This manager does not handle click events directly.
 */
public class GUIExampleManager {

    private static final String MENU_ID = "example";

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final Logger log;

    public GUIExampleManager(Logger log) {
        this.log = log;
    }

    /**
     * Opens the example GUI for a player.
     *
     * @param player The player opening the GUI.
     */
    public void open(Player player) {
        if (player == null) {
            return;
        }

        Map<String, ButtonResponseModel> responses = loadResponses();

        FillerItemModel fillerItem = loadFillerItem(responses);
        Map<String, ButtonModel> buttons = loadButtons(responses);
        NavigationBarModel navigationBar = loadNavigationBar(responses);

        int rows = getSafeRows();
        int inventorySize = rows * 9;

        MenuHolderModel holder = new MenuHolderModel(
                player,
                MENU_ID,
                ConfigFile.getGuiIdleTimeoutSeconds()
        );

        Inventory inventory = Bukkit.createInventory(
                holder,
                inventorySize,
                renderTitle(GUIExampleFile.getTitle())
        );

        holder.setInventory(inventory);

        holder.setData("responses", responses);
        holder.setData("fillerItem", fillerItem);
        holder.setData("buttons", buttons);
        holder.setData("navigationBar", navigationBar);

        Set<Integer> occupiedSlots = new LinkedHashSet<>();

        placeNavigationButtons(inventory, holder, navigationBar, rows, occupiedSlots);
        placeNormalButtons(inventory, holder, buttons, occupiedSlots);

        if (GUIExampleFile.isFillerEnabled()) {
            FillerItemParser.fillOpenSlotsSkippingRegisteredSlots(inventory, holder, fillerItem);
        }

        player.openInventory(inventory);
        sendOpenResponse(player, responses);
    }

    /**
     * Loads all reusable responses from menu.responses.
     *
     * @return Loaded response models keyed by response id.
     */
    private Map<String, ButtonResponseModel> loadResponses() {
        Map<String, ButtonResponseModel> responses = new LinkedHashMap<>();
        ConfigurationSection responsesSection = GUIExampleFile.getResponsesSection();

        if (responsesSection == null) {
            warn("GUIExample.yml is missing menu.responses.");
            return responses;
        }

        for (String responseId : responsesSection.getKeys(false)) {
            ConfigurationSection responseSection = responsesSection.getConfigurationSection(responseId);

            if (responseSection == null) {
                continue;
            }

            responses.put(responseId, ButtonResponseModel.fromSection(responseId, responseSection));
        }

        return responses;
    }

    /**
     * Loads the configured filler item.
     *
     * @param responses Loaded reusable responses.
     * @return Loaded filler item model.
     */
    private FillerItemModel loadFillerItem(Map<String, ButtonResponseModel> responses) {
        ConfigurationSection fillerSection = GUIExampleFile.getFillerItemSection();

        String responseType = GUIExampleFile.getFillerResponseType();
        ButtonResponseModel response = resolveResponse(responseType, responses);

        return FillerItemModel.fromSection(fillerSection, response);
    }

    /**
     * Loads all normal buttons from menu.buttons.
     *
     * @param responses Loaded reusable responses.
     * @return Loaded button models keyed by button id.
     */
    private Map<String, ButtonModel> loadButtons(Map<String, ButtonResponseModel> responses) {
        Map<String, ButtonModel> buttons = new LinkedHashMap<>();
        ConfigurationSection buttonsSection = GUIExampleFile.getButtonsSection();

        if (buttonsSection == null) {
            warn("GUIExample.yml is missing menu.buttons.");
            return buttons;
        }

        for (String buttonId : buttonsSection.getKeys(false)) {
            ConfigurationSection buttonSection = buttonsSection.getConfigurationSection(buttonId);

            if (buttonSection == null) {
                continue;
            }

            ButtonModel button = ButtonModel.fromSection(buttonId, buttonSection, responses);

            if (button != null && button.isEnabled()) {
                buttons.put(buttonId, button);
            }
        }

        return buttons;
    }

    /**
     * Loads the navigation bar from menu.navigation.
     *
     * @param responses Loaded reusable responses.
     * @return Loaded navigation bar model.
     */
    private NavigationBarModel loadNavigationBar(Map<String, ButtonResponseModel> responses) {
        return NavigationBarModel.fromSection(GUIExampleFile.getNavigationSection(), responses);
    }

    /**
     * Places navigation buttons first so normal buttons can be shifted
     * away from the navigation row if there is a slot conflict.
     */
    private void placeNavigationButtons(
            Inventory inventory,
            MenuHolderModel holder,
            NavigationBarModel navigationBar,
            int rows,
            Set<Integer> occupiedSlots
    ) {
        if (inventory == null || holder == null || navigationBar == null || !navigationBar.isEnabled()) {
            return;
        }

        for (NavigationBarModel.NavigationButtonModel navigationButton : navigationBar.getButtons().values()) {
            if (navigationButton == null || !navigationButton.isEnabled()) {
                continue;
            }

            int requestedSlot = navigationButton.getAbsoluteSlot(rows);
            int safeSlot = findSafeSlot(requestedSlot, inventory.getSize(), occupiedSlots);

            if (safeSlot < 0) {
                warn("Could not place navigation button '" + navigationButton.getNavigationId() + "' because no free slot exists.");
                continue;
            }

            inventory.setItem(safeSlot, MenuItemBuilder.fromNavigationButton(navigationButton));
            holder.registerNavigationSlot(safeSlot, navigationButton.getNavigationId());
            occupiedSlots.add(safeSlot);
        }
    }

    /**
     * Places normal buttons after navigation buttons.
     */
    private void placeNormalButtons(
            Inventory inventory,
            MenuHolderModel holder,
            Map<String, ButtonModel> buttons,
            Set<Integer> occupiedSlots
    ) {
        if (inventory == null || holder == null || buttons == null || buttons.isEmpty()) {
            return;
        }

        for (ButtonModel button : buttons.values()) {
            if (button == null || !button.isEnabled()) {
                continue;
            }

            int requestedSlot = button.getSlot();
            int safeSlot = findSafeSlot(requestedSlot, inventory.getSize(), occupiedSlots);

            if (safeSlot < 0) {
                warn("Could not place button '" + button.getButtonId() + "' because no free slot exists.");
                continue;
            }

            inventory.setItem(safeSlot, MenuItemBuilder.fromButton(button));
            holder.registerButtonSlot(safeSlot, button.getButtonId());
            occupiedSlots.add(safeSlot);
        }
    }

    /**
     * Sends the menu open response if configured.
     */
    private void sendOpenResponse(Player player, Map<String, ButtonResponseModel> responses) {
        ButtonResponseModel openResponse = resolveResponse("open", responses);

        GUIResponseManager.send(player, openResponse);
    }

    /**
     * Finds a valid free slot.
     * <p>
     * Search order:
     * 1. Requested slot
     * 2. Backward from requested slot
     * 3. Forward from requested slot
     *
     * @param requestedSlot The requested slot.
     * @param inventorySize The inventory size.
     * @param occupiedSlots Already occupied/reserved slots.
     * @return A safe slot, or -1 if no slot is available.
     */
    private int findSafeSlot(int requestedSlot, int inventorySize, Set<Integer> occupiedSlots) {
        if (inventorySize <= 0) {
            return -1;
        }

        Set<Integer> safeOccupiedSlots = occupiedSlots == null ? Set.of() : occupiedSlots;

        if (isSlotFree(requestedSlot, inventorySize, safeOccupiedSlots)) {
            return requestedSlot;
        }

        int clampedRequestedSlot = Math.max(0, Math.min(inventorySize - 1, requestedSlot));

        for (int slot = clampedRequestedSlot - 1; slot >= 0; slot--) {
            if (isSlotFree(slot, inventorySize, safeOccupiedSlots)) {
                return slot;
            }
        }

        for (int slot = clampedRequestedSlot + 1; slot < inventorySize; slot++) {
            if (isSlotFree(slot, inventorySize, safeOccupiedSlots)) {
                return slot;
            }
        }

        return -1;
    }

    private boolean isSlotFree(int slot, int inventorySize, Set<Integer> occupiedSlots) {
        return slot >= 0 && slot < inventorySize && !occupiedSlots.contains(slot);
    }

    private ButtonResponseModel resolveResponse(String responseType, Map<String, ButtonResponseModel> responses) {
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

    private int getSafeRows() {
        return Math.max(1, Math.min(6, GUIExampleFile.getRows()));
    }

    private Component renderTitle(String title) {
        if (title == null || title.isBlank()) {
            return MINI_MESSAGE.deserialize("<dark_gray>Example Menu");
        }

        return MINI_MESSAGE.deserialize(title);
    }

    private void warn(String message) {
        if (log == null || message == null || message.isBlank()) {
            return;
        }

        log.warning("⚠️\t" + message);
    }

    public String getMenuId() {
        return MENU_ID;
    }
}