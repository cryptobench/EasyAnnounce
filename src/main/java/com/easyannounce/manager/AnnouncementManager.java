package com.easyannounce.manager;

import com.easyannounce.EasyAnnounce;
import com.easyannounce.config.ScheduledAnnouncement;
import com.easyannounce.util.ColorParser;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class AnnouncementManager {

    private final EasyAnnounce plugin;
    private final ScheduledExecutorService scheduler;
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public AnnouncementManager(EasyAnnounce plugin) {
        this.plugin = plugin;
        this.scheduler = Executors.newScheduledThreadPool(2);
    }

    public void startAll() {
        stopAll();

        for (ScheduledAnnouncement announcement : plugin.getConfig().getScheduledAnnouncements()) {
            if (announcement.enabled && !announcement.message.isEmpty()) {
                startAnnouncement(announcement);
            }
        }
    }

    private void startAnnouncement(ScheduledAnnouncement announcement) {
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
            () -> broadcast(announcement),
            announcement.intervalSeconds,
            announcement.intervalSeconds,
            TimeUnit.SECONDS
        );

        scheduledTasks.put(announcement.id, future);
    }

    private void broadcast(ScheduledAnnouncement announcement) {
        if (announcement.message.isEmpty()) {
            return;
        }

        String fullMessage = announcement.prefix + announcement.message;

        Universe universe = Universe.get();
        if (universe == null) {
            return;
        }

        for (PlayerRef playerRef : universe.getPlayers()) {
            if (!announcement.permission.isEmpty()) {
                if (!PermissionsModule.get().hasPermission(playerRef.getUuid(), announcement.permission)) {
                    continue;
                }
            }

            // Replace placeholders with player-specific values
            String playerMessage = ColorParser.replacePlaceholders(fullMessage, playerRef.getUsername());

            // Parse and send each line as a separate message
            for (Message message : ColorParser.parseMultiLine(playerMessage)) {
                playerRef.sendMessage(message);
            }
        }
    }

    /**
     * Broadcasts a raw message to all online players.
     * Supports color codes, formatting tags, newlines, and placeholders.
     */
    public void broadcastRaw(String rawMessage) {
        Universe universe = Universe.get();
        if (universe == null) {
            return;
        }

        for (PlayerRef playerRef : universe.getPlayers()) {
            // Replace placeholders with player-specific values
            String playerMessage = ColorParser.replacePlaceholders(rawMessage, playerRef.getUsername());

            // Parse and send each line as a separate message
            for (Message message : ColorParser.parseMultiLine(playerMessage)) {
                playerRef.sendMessage(message);
            }
        }
    }

    public void stopAll() {
        for (ScheduledFuture<?> future : scheduledTasks.values()) {
            future.cancel(false);
        }
        scheduledTasks.clear();
    }

    public void restart() {
        stopAll();
        startAll();
    }

    public void shutdown() {
        stopAll();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }

    public Map<String, AnnouncementStatus> getStatus() {
        Map<String, AnnouncementStatus> status = new LinkedHashMap<>();

        for (ScheduledAnnouncement announcement : plugin.getConfig().getScheduledAnnouncements()) {
            boolean running = scheduledTasks.containsKey(announcement.id) &&
                             !scheduledTasks.get(announcement.id).isCancelled();
            status.put(announcement.id, new AnnouncementStatus(
                announcement.enabled,
                running,
                announcement.intervalSeconds
            ));
        }

        return status;
    }

    public record AnnouncementStatus(boolean enabled, boolean running, int intervalSeconds) {}
}
