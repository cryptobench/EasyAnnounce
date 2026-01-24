package com.easyannounce.commands;

import com.easyannounce.EasyAnnounce;
import com.easyannounce.util.ColorParser;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;

import java.awt.Color;

/**
 * Console/player command to broadcast a raw message to all online players.
 *
 * Usage: broadcast <message>
 *
 * Supports:
 * - Hex colors: {#RRGGBB}
 * - Bold: {bold} / {/bold}
 * - Italic: {italic} / {/italic}
 * - Newlines: \n
 * - Placeholders: {player}, {username}
 *
 * Example:
 * broadcast {#555555}-----------{#FFAA00}{bold}STORE{/bold}{#555555}-----------\n{#FFFF55}{username} {#AAAAAA}purchased {#FFAA00}{bold}Wanderer{/bold}
 */
public class BroadcastCommand extends CommandBase {

    private static final Color GREEN = new Color(85, 255, 85);
    private static final Color RED = new Color(255, 85, 85);
    private static final Color GRAY = new Color(170, 170, 170);

    private final EasyAnnounce plugin;

    public BroadcastCommand(EasyAnnounce plugin) {
        super("broadcast", "Broadcast a message to all online players");
        this.plugin = plugin;
        setAllowsExtraArguments(true);
        requirePermission("announce.broadcast");
    }

    @Override
    protected void executeSync(CommandContext ctx) {
        String input = ctx.getInputString().trim();

        // Remove the command name from the input to get just the message
        // Input format: "broadcast <message>"
        String message;
        if (input.toLowerCase().startsWith("broadcast ")) {
            message = input.substring("broadcast ".length()).trim();
        } else {
            message = "";
        }

        if (message.isEmpty()) {
            ctx.sendMessage(Message.raw("Usage: broadcast <message>").color(RED));
            ctx.sendMessage(Message.raw("").color(GRAY));
            ctx.sendMessage(Message.raw("Color codes: {#RRGGBB}").color(GRAY));
            ctx.sendMessage(Message.raw("Formatting: {bold}, {/bold}, {italic}, {/italic}").color(GRAY));
            ctx.sendMessage(Message.raw("Newlines: {nl}").color(GRAY));
            ctx.sendMessage(Message.raw("Placeholders: {player}, {username}").color(GRAY));
            ctx.sendMessage(Message.raw("").color(GRAY));
            ctx.sendMessage(Message.raw("Example:").color(GRAY));
            ctx.sendMessage(Message.raw("broadcast {#FFAA00}{bold}STORE{/bold} {#AAAAAA}Sale!").color(GRAY));
            return;
        }

        // Broadcast the message
        plugin.getAnnouncementManager().broadcastRaw(message);

        // Confirm to sender
        ctx.sendMessage(Message.raw("Broadcast sent!").color(GREEN));
    }
}
