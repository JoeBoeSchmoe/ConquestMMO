package org.conquestPlugins.conquestMMO;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionManager;
import org.conquestPlugins.conquestMMO.commandHandler.permissionHandler.PermissionModels;
import org.conquestPlugins.conquestMMO.configurationHandler.configurationFiles.ConfigFile;
import org.conquestPlugins.conquestMMO.responseHandler.MessageResponseManager;
import org.conquestPlugins.conquestMMO.responseHandler.messageModels.AdminMessageModels;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 🔔	UpdateManager
 * Checks for ConquestMMO updates and notifies administrators
 * when a newer version becomes available.
 */
public final class UpdateManager implements Listener {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(REQUEST_TIMEOUT)
            .build();

    private static UpdateManager listenerInstance;
    private static BukkitTask checkTask;

    private static volatile boolean checkRunning;
    private static volatile boolean updateAvailable;
    private static volatile String latestVersion = "";

    private UpdateManager() {
        // Listener instance only
    }

    /**
     * Starts update checks and join notifications when enabled.
     * <p>
     * Safe to call during:
     * - plugin enable
     * - plugin reload
     */
    public static void initialize() {
        shutdown();

        ConquestMMO plugin = ConquestMMO.getInstance();
        Logger logger = plugin.getLogger();

        if (!ConfigFile.isUpdateNotifyEnabled()) {
            logger.info("🔔\tUpdate notifications are disabled in config.yml.");
            return;
        }

        String versionUrl = ConfigFile.getUpdateVersionUrl();

        if (versionUrl == null || versionUrl.isBlank()) {
            logger.warning(
                    "⚠️\tUpdate notifications are enabled, but "
                            + "general.notify-update.version-url is empty."
            );
            return;
        }

        listenerInstance = new UpdateManager();
        Bukkit.getPluginManager().registerEvents(listenerInstance, plugin);

        checkNow();

        long intervalMinutes = ConfigFile.getUpdateCheckIntervalMinutes();
        long intervalTicks = intervalMinutes * 60L * 20L;

        checkTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                plugin,
                UpdateManager::performUpdateCheckSafely,
                intervalTicks,
                intervalTicks
        );

        logger.info(
                "🔔\tUpdate checks enabled. Interval: "
                        + intervalMinutes
                        + " minute(s)."
        );
    }

    /**
     * Stops update checks and unregisters the join notification listener.
     * <p>
     * Safe to call during:
     * - plugin disable
     * - plugin reload
     */
    public static void shutdown() {
        if (checkTask != null) {
            checkTask.cancel();
            checkTask = null;
        }

        if (listenerInstance != null) {
            HandlerList.unregisterAll(listenerInstance);
            listenerInstance = null;
        }

        checkRunning = false;
        updateAvailable = false;
        latestVersion = "";
    }

    /**
     * Runs an immediate update check asynchronously.
     */
    public static void checkNow() {
        if (!ConfigFile.isUpdateNotifyEnabled()) {
            return;
        }

        String versionUrl = ConfigFile.getUpdateVersionUrl();

        if (versionUrl == null || versionUrl.isBlank()) {
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(
                ConquestMMO.getInstance(),
                UpdateManager::performUpdateCheckSafely
        );
    }

    /**
     * Notifies eligible administrators when they join
     * and an available update is already known.
     *
     * @param event player join event
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!ConfigFile.isUpdateNotifyEnabled()
                || !ConfigFile.isUpdateNotifyOnJoin()
                || !updateAvailable) {
            return;
        }

        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskLater(
                ConquestMMO.getInstance(),
                () -> notifyPlayerIfEligible(player),
                40L
        );
    }

    /**
     * Performs the remote version check while preventing
     * overlapping checks.
     */
    private static void performUpdateCheckSafely() {
        if (checkRunning) {
            return;
        }

        checkRunning = true;

        try {
            String currentVersion = getCurrentVersion();
            String remoteVersion = fetchRemoteVersion(
                    ConfigFile.getUpdateVersionUrl()
            );

            if (remoteVersion.isBlank()) {
                return;
            }

            latestVersion = remoteVersion;

            boolean wasUpdateAvailable = updateAvailable;
            updateAvailable = isNewerVersion(remoteVersion, currentVersion);

            if (!updateAvailable || wasUpdateAvailable) {
                return;
            }

            ConquestMMO plugin = ConquestMMO.getInstance();

            plugin.getLogger().warning(
                    "🔔\tA new ConquestMMO update is available: "
                            + currentVersion
                            + " -> "
                            + remoteVersion
            );

            Bukkit.getScheduler().runTask(
                    plugin,
                    UpdateManager::notifyOnlineAdmins
            );
        } catch (Exception exception) {
            ConquestMMO.getInstance().getLogger().log(
                    Level.WARNING,
                    "⚠️\tFailed to check for ConquestMMO updates.",
                    exception
            );
        } finally {
            checkRunning = false;
        }
    }

    /**
     * Fetches the latest version string from the configured URL.
     *
     * @param versionUrl remote version file URL
     * @return first line of the remote response
     * @throws IOException if the request fails
     * @throws InterruptedException if the request is interrupted
     */
    private static String fetchRemoteVersion(String versionUrl)
            throws IOException, InterruptedException {

        URI uri = URI.create(versionUrl);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("User-Agent", buildUserAgent())
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException(
                    "Update check returned HTTP " + response.statusCode()
            );
        }

        return firstLine(response.body());
    }

    /**
     * Notifies all eligible administrators currently online.
     */
    private static void notifyOnlineAdmins() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            notifyPlayerIfEligible(player);
        }
    }

    /**
     * Sends an update notification when the player is still online
     * and has the required permission.
     *
     * @param player player to evaluate
     */
    private static void notifyPlayerIfEligible(Player player) {
        if (!player.isOnline()) {
            return;
        }

        if (!PermissionManager.has(
                player,
                PermissionModels.ADMIN_NOTIFY_UPDATE
        )) {
            return;
        }

        sendUpdateMessage(player);
    }

    /**
     * Sends the configured update notification to one administrator.
     *
     * @param player notification recipient
     */
    private static void sendUpdateMessage(Player player) {
        String versionUrl = ConfigFile.getUpdateVersionUrl();
        String downloadUrl = ConfigFile.getUpdateDownloadUrl();

        if (downloadUrl == null || downloadUrl.isBlank()) {
            downloadUrl = versionUrl;
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("current_version", getCurrentVersion());
        placeholders.put("latest_version", latestVersion);
        placeholders.put("version_url", valueOrEmpty(versionUrl));
        placeholders.put("download_url", valueOrEmpty(downloadUrl));

        MessageResponseManager.send(
                player,
                AdminMessageModels.UPDATE_AVAILABLE,
                Map.copyOf(placeholders)
        );
    }

    /**
     * Returns the currently running ConquestMMO version.
     *
     * @return installed plugin version
     */
    private static String getCurrentVersion() {
        return ConquestMMO.getInstance()
                .getPluginMeta()
                .getVersion();
    }

    /**
     * Builds a descriptive user agent for update requests.
     *
     * @return HTTP user-agent value
     */
    private static String buildUserAgent() {
        return "ConquestMMO/" + getCurrentVersion();
    }

    /**
     * Compares simple numeric version strings.
     * <p>
     * Examples:
     * - 1.0.1 is newer than 1.0.0
     * - 1.2.0 is newer than 1.1.9
     * - 2.0.0 is newer than 1.9.9
     *
     * @param latest remote version
     * @param current installed version
     * @return true when the remote version is newer
     */
    private static boolean isNewerVersion(String latest, String current) {
        int[] latestParts = parseVersionParts(latest);
        int[] currentParts = parseVersionParts(current);

        int length = Math.max(latestParts.length, currentParts.length);

        for (int index = 0; index < length; index++) {
            int latestPart = getVersionPart(latestParts, index);
            int currentPart = getVersionPart(currentParts, index);

            if (latestPart > currentPart) {
                return true;
            }

            if (latestPart < currentPart) {
                return false;
            }
        }

        return false;
    }

    /**
     * Converts a version string into numeric components.
     *
     * @param version version string
     * @return numeric version components
     */
    private static int[] parseVersionParts(String version) {
        if (version == null || version.isBlank()) {
            return new int[0];
        }

        String normalized = version
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceFirst("^v", "");

        String[] rawParts = normalized.split("[^0-9]+");
        int[] parts = new int[rawParts.length];

        for (int index = 0; index < rawParts.length; index++) {
            parts[index] = parseVersionPart(rawParts[index]);
        }

        return parts;
    }

    private static int parseVersionPart(String rawPart) {
        if (rawPart == null || rawPart.isBlank()) {
            return 0;
        }

        try {
            return Integer.parseInt(rawPart);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static int getVersionPart(int[] parts, int index) {
        return index < parts.length ? parts[index] : 0;
    }

    private static String firstLine(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }

        String[] lines = body.trim().split("\\R", 2);
        return lines.length == 0 ? "" : lines[0].trim();
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}