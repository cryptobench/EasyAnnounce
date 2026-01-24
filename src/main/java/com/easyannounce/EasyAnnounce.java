package com.easyannounce;

import com.easyannounce.commands.AnnounceCommand;
import com.easyannounce.commands.BroadcastCommand;
import com.easyannounce.config.AnnounceConfig;
import com.easyannounce.listener.PlayerJoinListener;
import com.easyannounce.manager.AnnouncementManager;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

public class EasyAnnounce extends JavaPlugin {

    private AnnounceConfig config;
    private AnnouncementManager announcementManager;
    private PlayerJoinListener joinListener;

    public EasyAnnounce(JavaPluginInit init) {
        super(init);
    }

    @Override
    public void setup() {
        this.config = new AnnounceConfig(getDataDirectory());
        this.announcementManager = new AnnouncementManager(this);
        this.joinListener = new PlayerJoinListener(this);

        getCommandRegistry().registerCommand(new AnnounceCommand(this));
        getCommandRegistry().registerCommand(new BroadcastCommand(this));
        getEventRegistry().registerGlobal(PlayerConnectEvent.class, joinListener::onPlayerConnect);
    }

    @Override
    public void start() {
        announcementManager.startAll();
    }

    @Override
    public void shutdown() {
        if (announcementManager != null) {
            announcementManager.shutdown();
        }
    }

    public AnnounceConfig getConfig() {
        return config;
    }

    public AnnouncementManager getAnnouncementManager() {
        return announcementManager;
    }
}
