package com.easyannounce.listener;

import com.easyannounce.EasyAnnounce;
import com.easyannounce.config.JoinMessagesConfig;
import com.easyannounce.util.ColorParser;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;

public class PlayerJoinListener {

    private final EasyAnnounce plugin;

    public PlayerJoinListener(EasyAnnounce plugin) {
        this.plugin = plugin;
    }

    public void onPlayerConnect(PlayerConnectEvent event) {
        JoinMessagesConfig joinConfig = plugin.getConfig().getJoinMessages();

        if (!joinConfig.enabled || joinConfig.messages.isEmpty()) {
            return;
        }

        PlayerRef player = event.getPlayerRef();
        String playerName = player.getUsername();

        for (String rawMessage : joinConfig.messages) {
            String fullMessage = joinConfig.prefix + rawMessage;
            String processed = ColorParser.replacePlaceholders(fullMessage, playerName);

            // Support multi-line messages
            for (Message message : ColorParser.parseMultiLine(processed)) {
                player.sendMessage(message);
            }
        }
    }
}
