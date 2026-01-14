package com.easyannounce.commands;

import com.easyannounce.EasyAnnounce;
import com.easyannounce.config.ScheduledAnnouncement;
import com.easyannounce.manager.AnnouncementManager;
import com.easyannounce.util.Messages;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.Map;

public class AnnounceCommand extends AbstractPlayerCommand {

    private final EasyAnnounce plugin;

    public AnnounceCommand(EasyAnnounce plugin) {
        super("announce", "Manage server announcements");
        this.plugin = plugin;
        setAllowsExtraArguments(true);
    }

    @Override
    protected void execute(@Nonnull CommandContext ctx,
                          @Nonnull Store<EntityStore> store,
                          @Nonnull Ref<EntityStore> playerRef,
                          @Nonnull PlayerRef playerData,
                          @Nonnull World world) {

        Player player = store.getComponent(playerRef, Player.getComponentType());
        if (player == null || !player.hasPermission("announce.admin")) {
            playerData.sendMessage(Messages.noPermission());
            return;
        }

        String[] args = ctx.getInputString().trim().split("\\s+");

        if (args.length < 2) {
            showUsage(playerData);
            return;
        }

        String subCommand = args[1].toLowerCase();

        switch (subCommand) {
            case "reload" -> handleReload(playerData);
            case "status" -> handleStatus(playerData);
            case "list" -> handleList(playerData);
            case "toggle" -> handleToggle(playerData, args);
            default -> showUsage(playerData);
        }
    }

    private void showUsage(PlayerRef playerData) {
        playerData.sendMessage(Messages.header());
        playerData.sendMessage(Messages.command("announce reload", "Reload config"));
        playerData.sendMessage(Messages.command("announce status", "Show announcement status"));
        playerData.sendMessage(Messages.command("announce list", "List all announcements"));
        playerData.sendMessage(Messages.command("announce toggle <id>", "Enable/disable an announcement"));
    }

    private void handleReload(PlayerRef playerData) {
        plugin.getConfig().reload();
        plugin.getAnnouncementManager().restart();
        playerData.sendMessage(Messages.configReloaded());
    }

    private void handleStatus(PlayerRef playerData) {
        playerData.sendMessage(Messages.statusHeader());

        Map<String, AnnouncementManager.AnnouncementStatus> status =
            plugin.getAnnouncementManager().getStatus();

        for (Map.Entry<String, AnnouncementManager.AnnouncementStatus> entry : status.entrySet()) {
            AnnouncementManager.AnnouncementStatus as = entry.getValue();
            String statusText = as.running() ? "RUNNING" : (as.enabled() ? "STOPPED" : "DISABLED");
            playerData.sendMessage(Messages.statusEntry(
                entry.getKey(),
                statusText,
                as.intervalSeconds()
            ));
        }

        boolean joinEnabled = plugin.getConfig().getJoinMessages().enabled;
        playerData.sendMessage(Messages.joinStatus(joinEnabled));
    }

    private void handleList(PlayerRef playerData) {
        playerData.sendMessage(Messages.listHeader());

        for (ScheduledAnnouncement announcement : plugin.getConfig().getScheduledAnnouncements()) {
            playerData.sendMessage(Messages.listEntry(
                announcement.id,
                announcement.enabled,
                announcement.intervalSeconds
            ));
        }
    }

    private void handleToggle(PlayerRef playerData, String[] args) {
        if (args.length < 3) {
            playerData.sendMessage(Messages.usageToggle());
            return;
        }

        String id = args[2];
        ScheduledAnnouncement announcement = plugin.getConfig().findAnnouncement(id);

        if (announcement == null) {
            playerData.sendMessage(Messages.announcementNotFound(id));
            return;
        }

        announcement.enabled = !announcement.enabled;
        plugin.getConfig().save();
        plugin.getAnnouncementManager().restart();

        playerData.sendMessage(Messages.announcementToggled(id, announcement.enabled));
    }
}
