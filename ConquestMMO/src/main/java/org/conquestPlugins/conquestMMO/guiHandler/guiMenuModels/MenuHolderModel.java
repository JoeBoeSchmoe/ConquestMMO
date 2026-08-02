package org.conquestPlugins.conquestMMO.guiHandler.guiMenuModels;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.*;

/**
 * 🧩	MenuHolderModel
 * Stores runtime data for an opened GUI menu.
 * <p>
 * Used to:
 * - Identify which player owns the open menu
 * - Identify which menu is currently open
 * - Track idle timeout state
 * - Track button, navigation, and filler slots
 * - Carry temporary menu/session data between GUI steps
 */
public class MenuHolderModel implements InventoryHolder {

    private final UUID playerId;
    private final String playerName;
    private final String menuId;

    private final long openedAtMillis;
    private long lastInteractionMillis;

    private final int timeoutSeconds;

    private Inventory inventory;

    private final Map<Integer, String> buttonSlots;
    private final Map<Integer, String> navigationSlots;
    private final Set<Integer> fillerSlots;

    private final Map<String, Object> data;

    public MenuHolderModel(Player player, String menuId, int timeoutSeconds) {
        this.playerId = player.getUniqueId();
        this.playerName = player.getName();
        this.menuId = menuId;

        this.openedAtMillis = System.currentTimeMillis();
        this.lastInteractionMillis = openedAtMillis;

        this.timeoutSeconds = Math.max(0, timeoutSeconds);

        this.buttonSlots = new HashMap<>();
        this.navigationSlots = new HashMap<>();
        this.fillerSlots = new HashSet<>();

        this.data = new HashMap<>();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getMenuId() {
        return menuId;
    }

    public long getOpenedAtMillis() {
        return openedAtMillis;
    }

    public long getLastInteractionMillis() {
        return lastInteractionMillis;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(playerId);
    }

    public boolean isPlayer(Player player) {
        return player != null && player.getUniqueId().equals(playerId);
    }

    public boolean isPlayerOnline() {
        return getPlayer() != null;
    }

    /**
     * Updates the last interaction time.
     * <p>
     * Call this when the player clicks a valid GUI slot,
     * clicks filler, changes page, or otherwise interacts with the menu.
     */
    public void touch() {
        this.lastInteractionMillis = System.currentTimeMillis();
    }

    public boolean isTimeoutEnabled() {
        return timeoutSeconds > 0;
    }

    public long getIdleMillis() {
        return System.currentTimeMillis() - lastInteractionMillis;
    }

    public long getIdleSeconds() {
        return getIdleMillis() / 1000L;
    }

    public boolean isIdleTimedOut() {
        if (!isTimeoutEnabled()) {
            return false;
        }

        return getIdleSeconds() >= timeoutSeconds;
    }

    public long getRemainingTimeoutSeconds() {
        if (!isTimeoutEnabled()) {
            return -1L;
        }

        long remaining = timeoutSeconds - getIdleSeconds();
        return Math.max(0L, remaining);
    }

    public void closeMenu() {
        Player player = getPlayer();

        if (player == null) {
            return;
        }

        player.closeInventory();
    }

    public boolean closeIfTimedOut() {
        if (!isIdleTimedOut()) {
            return false;
        }

        closeMenu();
        return true;
    }

    public void registerButtonSlot(int slot, String buttonId) {
        if (slot < 0 || buttonId == null || buttonId.isBlank()) {
            return;
        }

        buttonSlots.put(slot, buttonId);
    }

    public void registerNavigationSlot(int slot, String navigationId) {
        if (slot < 0 || navigationId == null || navigationId.isBlank()) {
            return;
        }

        navigationSlots.put(slot, navigationId);
    }

    public void registerFillerSlot(int slot) {
        if (slot < 0) {
            return;
        }

        fillerSlots.add(slot);
    }

    public boolean isButtonSlot(int slot) {
        return buttonSlots.containsKey(slot);
    }

    public boolean isNavigationSlot(int slot) {
        return navigationSlots.containsKey(slot);
    }

    public boolean isFillerSlot(int slot) {
        return fillerSlots.contains(slot);
    }

    public String getButtonId(int slot) {
        return buttonSlots.get(slot);
    }

    public String getNavigationId(int slot) {
        return navigationSlots.get(slot);
    }

    public Map<Integer, String> getButtonSlots() {
        return buttonSlots;
    }

    public Map<Integer, String> getNavigationSlots() {
        return navigationSlots;
    }

    public Set<Integer> getFillerSlots() {
        return fillerSlots;
    }

    public void setData(String key, Object value) {
        if (key == null || key.isBlank()) {
            return;
        }

        if (value == null) {
            data.remove(key);
            return;
        }

        data.put(key, value);
    }

    public Object getData(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }

        return data.get(key);
    }

    public <T> T getData(String key, Class<T> type) {
        Object value = getData(key);

        if (!type.isInstance(value)) {
            return null;
        }

        return type.cast(value);
    }

    public boolean hasData(String key) {
        return key != null && !key.isBlank() && data.containsKey(key);
    }

    public void removeData(String key) {
        if (key == null || key.isBlank()) {
            return;
        }

        data.remove(key);
    }

    public Map<String, Object> getDataMap() {
        return data;
    }
}