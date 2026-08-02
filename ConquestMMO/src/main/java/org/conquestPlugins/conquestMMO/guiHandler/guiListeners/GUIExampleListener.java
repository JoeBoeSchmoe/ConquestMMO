package org.conquestPlugins.conquestMMO.guiHandler.guiListeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.conquestPlugins.conquestMMO.ConquestMMO;
import org.conquestPlugins.conquestMMO.cooldownHandler.GUIClickCooldownManager;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.ButtonModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.FillerItemModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.MenuHolderModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.NavigationBarModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities.GUIResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.GeneralMessageModels;

import java.util.Map;

/**
 * 🧩	GUIExampleListener
 * Handles click and drag behavior for the example GUI menu.
 * <p>
 * Current behavior:
 * - Cancels all clicks while the GUI is open
 * - Applies GUI click cooldown to registered GUI slots
 * - Hard-throttles GUI cooldown warning responses through GUIClickCooldownManager
 * - Plays filler response when filler slots are clicked
 * - Plays normal button response when the example button is clicked
 * - Plays previous/next navigation responses without changing pages
 * - Plays exit response and closes the inventory
 * - Applies normal button permission checks
 */
public class GUIExampleListener implements Listener {

    private static final String EXIT_NAVIGATION_ID = "exit";

    /**
     * Handles all inventory clicks while a ConquestMMO GUI is open.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        MenuHolderModel holder = getMenuHolder(event.getView().getTopInventory());

        if (holder == null) {
            return;
        }

        event.setCancelled(true);

        if (!holder.isPlayer(player)) {
            player.closeInventory();
            return;
        }

        holder.touch();

        int rawSlot = event.getRawSlot();
        int topInventorySize = event.getView().getTopInventory().getSize();

        if (rawSlot < 0 || rawSlot >= topInventorySize) {
            return;
        }

        if (holder.isButtonSlot(rawSlot)) {
            if (!passesGuiCooldown(player)) {
                return;
            }

            handleButtonClick(player, holder, rawSlot);
            return;
        }

        if (holder.isNavigationSlot(rawSlot)) {
            if (!passesGuiCooldown(player)) {
                return;
            }

            handleNavigationClick(player, holder, rawSlot);
            return;
        }

        if (holder.isFillerSlot(rawSlot)) {
            if (!passesGuiCooldown(player)) {
                return;
            }

            handleFillerClick(player, holder);
        }
    }

    /**
     * Cancels item dragging while a ConquestMMO GUI is open.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        MenuHolderModel holder = getMenuHolder(event.getView().getTopInventory());

        if (holder == null) {
            return;
        }

        event.setCancelled(true);

        if (!holder.isPlayer(player)) {
            player.closeInventory();
            return;
        }

        holder.touch();
    }

    /**
     * Handles normal configured button clicks.
     */
    private void handleButtonClick(Player player, MenuHolderModel holder, int slot) {
        String buttonId = holder.getButtonId(slot);

        if (buttonId == null || buttonId.isBlank()) {
            return;
        }

        Map<String, ButtonModel> buttons = getButtons(holder);

        if (buttons == null || buttons.isEmpty()) {
            return;
        }

        ButtonModel button = buttons.get(buttonId);

        if (button == null || !button.isEnabled()) {
            return;
        }

        if (button.hasPermissionRequirement() && !player.hasPermission(button.getPermission())) {
            GUIResponseManager.send(player, button.getNoPermissionResponse());
            return;
        }

        GUIResponseManager.send(player, button.getResponse());

        // Placeholder behavior for now.
        // Later this is where button-specific runtime logic can route.
    }

    /**
     * Handles previous, next, and exit navigation clicks.
     */
    private void handleNavigationClick(Player player, MenuHolderModel holder, int slot) {
        String navigationId = holder.getNavigationId(slot);

        if (navigationId == null || navigationId.isBlank()) {
            return;
        }

        NavigationBarModel navigationBar = holder.getData("navigationBar", NavigationBarModel.class);

        if (navigationBar == null || !navigationBar.isEnabled()) {
            return;
        }

        NavigationBarModel.NavigationButtonModel navigationButton = navigationBar.getButton(navigationId);

        if (navigationButton == null || !navigationButton.isEnabled()) {
            return;
        }

        GUIResponseManager.send(player, navigationButton.getResponse());

        if (EXIT_NAVIGATION_ID.equalsIgnoreCase(navigationId)) {
            closeNextTick(player);
        }

        // Previous and next intentionally do not change pages in this test GUI.
        // They only play their configured responses.
    }

    /**
     * Handles filler item clicks.
     */
    private void handleFillerClick(Player player, MenuHolderModel holder) {
        FillerItemModel fillerItem = holder.getData("fillerItem", FillerItemModel.class);

        if (fillerItem == null) {
            return;
        }

        GUIResponseManager.send(player, fillerItem.getResponse());
    }

    /**
     * Applies GUI click cooldown only to registered GUI slots.
     * <p>
     * The clicked action is blocked every time the player is on cooldown.
     * The warning response is separately throttled inside GUIClickCooldownManager
     * so expensive response features cannot be spammed.
     */
    private boolean passesGuiCooldown(Player player) {
        if (player == null) {
            return false;
        }

        if (GUIClickCooldownManager.tryUse(player.getUniqueId())) {
            return true;
        }

        if (GUIClickCooldownManager.trySendCooldownResponse(player.getUniqueId())) {
            MessageResponseManager.send(player, GeneralMessageModels.GUI_ON_COOLDOWN);
        }

        return false;
    }

    /**
     * Gets the holder from a top inventory if it belongs to this GUI system.
     */
    private MenuHolderModel getMenuHolder(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryHolder holder = inventory.getHolder();

        if (!(holder instanceof MenuHolderModel menuHolder)) {
            return null;
        }

        return menuHolder;
    }

    /**
     * Safely reads the loaded button map from the holder.
     */
    @SuppressWarnings("unchecked")
    private Map<String, ButtonModel> getButtons(MenuHolderModel holder) {
        Object rawButtons = holder.getData("buttons");

        if (!(rawButtons instanceof Map<?, ?>)) {
            return null;
        }

        return (Map<String, ButtonModel>) rawButtons;
    }

    /**
     * Closes the player's inventory one tick later.
     * <p>
     * This gives the configured exit response a chance to fire cleanly
     * before the inventory closes.
     */
    private void closeNextTick(Player player) {
        Bukkit.getScheduler().runTask(
                ConquestMMO.getInstance(),
                () -> player.closeInventory()
        );
    }
}