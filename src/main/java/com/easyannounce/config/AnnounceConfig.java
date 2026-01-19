package com.easyannounce.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AnnounceConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path configFile;
    private ConfigData data;

    public AnnounceConfig(Path dataDirectory) {
        this.configFile = dataDirectory.resolve("config.json");
        load();
    }

    public void load() {
        if (Files.exists(configFile)) {
            try (Reader reader = Files.newBufferedReader(configFile)) {
                data = GSON.fromJson(reader, ConfigData.class);
                if (data == null) {
                    data = new ConfigData();
                }
            } catch (Exception e) {
                data = new ConfigData();
            }
        } else {
            data = new ConfigData();
            save();
        }
    }

    public void save() {
        try {
            Files.createDirectories(configFile.getParent());
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception e) {
            // Ignore
        }
    }

    public void reload() {
        load();
    }

    public ConfigData getData() {
        return data;
    }

    public JoinMessagesConfig getJoinMessages() {
        return data.joinMessages;
    }

    public List<ScheduledAnnouncement> getScheduledAnnouncements() {
        return data.scheduledAnnouncements;
    }

    public ScheduledAnnouncement findAnnouncement(String id) {
        for (ScheduledAnnouncement announcement : data.scheduledAnnouncements) {
            if (announcement.id.equalsIgnoreCase(id)) {
                return announcement;
            }
        }
        return null;
    }

    public boolean announcementExists(String id) {
        return findAnnouncement(id) != null;
    }

    public void addAnnouncement(ScheduledAnnouncement announcement) {
        data.scheduledAnnouncements.add(announcement);
        save();
    }

    public void removeAnnouncement(String id) {
        data.scheduledAnnouncements.removeIf(a -> a.id.equalsIgnoreCase(id));
        save();
    }
}
