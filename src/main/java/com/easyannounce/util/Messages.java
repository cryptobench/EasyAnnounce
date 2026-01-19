package com.easyannounce.util;

import com.hypixel.hytale.server.core.Message;

import java.awt.Color;

public class Messages {

    private static final Color GREEN = new Color(85, 255, 85);
    private static final Color RED = new Color(255, 85, 85);
    private static final Color YELLOW = new Color(255, 255, 85);
    private static final Color GOLD = new Color(255, 170, 0);
    private static final Color GRAY = new Color(170, 170, 170);
    private static final Color AQUA = new Color(85, 255, 255);

    public static Message noPermission() {
        return Message.raw("No permission.").color(RED);
    }

    public static Message header() {
        return Message.raw("=== EasyAnnounce Commands ===").color(GOLD);
    }

    public static Message command(String cmd, String desc) {
        return Message.raw("/" + cmd).color(AQUA)
            .insert(Message.raw(" - " + desc).color(GRAY));
    }

    public static Message configReloaded() {
        return Message.raw("Config reloaded! Announcements restarted.").color(GREEN);
    }

    public static Message statusHeader() {
        return Message.raw("=== Announcement Status ===").color(GOLD);
    }

    public static Message statusEntry(String id, String status, int interval) {
        Color statusColor = switch (status) {
            case "RUNNING" -> GREEN;
            case "STOPPED" -> YELLOW;
            default -> RED;
        };

        return Message.raw(id + ": ").color(AQUA)
            .insert(Message.raw(status).color(statusColor))
            .insert(Message.raw(" (every " + interval + "s)").color(GRAY));
    }

    public static Message joinStatus(boolean enabled) {
        return Message.raw("Join Messages: ").color(AQUA)
            .insert(Message.raw(enabled ? "ENABLED" : "DISABLED").color(enabled ? GREEN : RED));
    }

    public static Message listHeader() {
        return Message.raw("=== Scheduled Announcements ===").color(GOLD);
    }

    public static Message listEntry(String id, boolean enabled, int interval) {
        return Message.raw("- " + id).color(enabled ? GREEN : RED)
            .insert(Message.raw(" (" + interval + "s interval)").color(GRAY));
    }

    public static Message announcementNotFound(String id) {
        return Message.raw("Announcement '" + id + "' not found.").color(RED);
    }

    public static Message announcementToggled(String id, boolean enabled) {
        return Message.raw("Announcement '" + id + "' is now ").color(YELLOW)
            .insert(Message.raw(enabled ? "ENABLED" : "DISABLED").color(enabled ? GREEN : RED));
    }

    public static Message usageToggle() {
        return Message.raw("Usage: /announce toggle <id>").color(RED);
    }

    public static Message usageEdit() {
        return Message.raw("Usage: /announce edit <id>").color(RED);
    }

    public static Message usageDelete() {
        return Message.raw("Usage: /announce delete <id>").color(RED);
    }

    public static Message announcementCreated(String id) {
        return Message.raw("Announcement '").color(GREEN)
            .insert(Message.raw(id).color(AQUA))
            .insert(Message.raw("' created!").color(GREEN));
    }

    public static Message announcementUpdated(String id) {
        return Message.raw("Announcement '").color(GREEN)
            .insert(Message.raw(id).color(AQUA))
            .insert(Message.raw("' updated!").color(GREEN));
    }

    public static Message announcementDeleted(String id) {
        return Message.raw("Announcement '").color(YELLOW)
            .insert(Message.raw(id).color(AQUA))
            .insert(Message.raw("' deleted.").color(YELLOW));
    }

    public static Message confirmDelete(String id) {
        return Message.raw("Type ").color(YELLOW)
            .insert(Message.raw("/announce delete " + id + " confirm").color(RED))
            .insert(Message.raw(" to confirm deletion.").color(YELLOW));
    }

    public static Message idAlreadyExists(String id) {
        return Message.raw("An announcement with ID '" + id + "' already exists.").color(RED);
    }

    public static Message idRequired() {
        return Message.raw("ID is required.").color(RED);
    }

    public static Message messageRequired() {
        return Message.raw("Message is required.").color(RED);
    }

    public static Message intervalMustBePositive() {
        return Message.raw("Interval must be a positive number.").color(RED);
    }

    public static Message openingEditor() {
        return Message.raw("Opening announcement editor...").color(GRAY);
    }
}
