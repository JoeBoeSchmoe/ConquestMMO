package org.conquestPlugins.conquestMMO.guiHandler.guiMenuUtilities;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.FillerItemModel;
import org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels.MenuHolderModel;

import java.util.HashSet;
import java.util.Set;

/**
 * 🔳	FillerItemParser
 * Places configured filler items into open GUI inventory slots.
 * <p>
 * This class only handles filler placement.
 * It does not:
 * - Open menus
 * - Handle clicks
 * - Play responses
 * - Build buttons
 * - Register normal button actions
 */
public final class FillerItemParser {

    private FillerItemParser() {
        // Utility class — prevent instantiation
    }

    /**
     * Fills every currently open inventory slot with the configured filler item.
     * <p>
     * A slot is considered open when it is empty or AIR.
     *
     * @param inventory The inventory being built.
     * @param holder    The menu holder used to register filler slots.
     * @param model     The configured filler item model.
     * @return The amount of filler slots placed.
     */
    public static int fillOpenSlots(Inventory inventory, MenuHolderModel holder, FillerItemModel model) {
        return fillOpenSlots(inventory, holder, model, Set.of());
    }

    /**
     * Fills every currently open inventory slot with the configured filler item,
     * while skipping manually reserved slots.
     *
     * @param inventory     The inventory being built.
     * @param holder        The menu holder used to register filler slots.
     * @param model         The configured filler item model.
     * @param reservedSlots Slots that should never receive filler.
     * @return The amount of filler slots placed.
     */
    public static int fillOpenSlots(
            Inventory inventory,
            MenuHolderModel holder,
            FillerItemModel model,
            Set<Integer> reservedSlots
    ) {
        if (inventory == null || model == null) {
            return 0;
        }

        ItemStack fillerItem = MenuItemBuilder.fromFiller(model);

        return fillOpenSlots(inventory, holder, fillerItem, reservedSlots);
    }

    /**
     * Fills every currently open inventory slot with the provided filler ItemStack.
     *
     * @param inventory     The inventory being built.
     * @param holder        The menu holder used to register filler slots.
     * @param fillerItem    The filler ItemStack to place.
     * @param reservedSlots Slots that should never receive filler.
     * @return The amount of filler slots placed.
     */
    public static int fillOpenSlots(
            Inventory inventory,
            MenuHolderModel holder,
            ItemStack fillerItem,
            Set<Integer> reservedSlots
    ) {
        if (inventory == null || isInvalidFiller(fillerItem)) {
            return 0;
        }

        Set<Integer> safeReservedSlots = reservedSlots == null ? Set.of() : reservedSlots;
        int placed = 0;

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (safeReservedSlots.contains(slot)) {
                continue;
            }

            if (!isOpenSlot(inventory, slot)) {
                continue;
            }

            inventory.setItem(slot, fillerItem.clone());

            if (holder != null) {
                holder.registerFillerSlot(slot);
            }

            placed++;
        }

        return placed;
    }

    /**
     * Builds a reserved slot set from the holder's registered normal
     * button slots and navigation slots.
     *
     * @param holder The menu holder.
     * @return A set of occupied interactive slots.
     */
    public static Set<Integer> getReservedSlots(MenuHolderModel holder) {
        if (holder == null) {
            return Set.of();
        }

        Set<Integer> reservedSlots = new HashSet<>();
        reservedSlots.addAll(holder.getButtonSlots().keySet());
        reservedSlots.addAll(holder.getNavigationSlots().keySet());

        return reservedSlots;
    }

    /**
     * Fills open slots while automatically skipping holder-registered
     * button and navigation slots.
     *
     * @param inventory The inventory being built.
     * @param holder    The menu holder used to register filler slots.
     * @param model     The configured filler item model.
     * @return The amount of filler slots placed.
     */
    public static int fillOpenSlotsSkippingRegisteredSlots(
            Inventory inventory,
            MenuHolderModel holder,
            FillerItemModel model
    ) {
        return fillOpenSlots(inventory, holder, model, getReservedSlots(holder));
    }

    /**
     * Checks whether a slot is empty and available for filler placement.
     *
     * @param inventory The inventory being checked.
     * @param slot      The slot being checked.
     * @return true if the slot can receive filler.
     */
    public static boolean isOpenSlot(Inventory inventory, int slot) {
        if (inventory == null || slot < 0 || slot >= inventory.getSize()) {
            return false;
        }

        ItemStack currentItem = inventory.getItem(slot);

        return currentItem == null || currentItem.getType() == Material.AIR;
    }

    /**
     * Checks whether a filler item is invalid.
     *
     * @param fillerItem The filler item.
     * @return true if the filler item should not be placed.
     */
    private static boolean isInvalidFiller(ItemStack fillerItem) {
        return fillerItem == null || fillerItem.getType() == Material.AIR;
    }
}