package com.easyannounce.config;

public class ScheduledAnnouncement {
    public String id = "";
    public boolean enabled = true;
    public int intervalSeconds = 60;
    public String prefix = "";
    public String message = "";
    public String permission = "";

    public ScheduledAnnouncement() {
    }

    public ScheduledAnnouncement(String id, int intervalSeconds, String prefix, String message) {
        this.id = id;
        this.intervalSeconds = intervalSeconds;
        this.prefix = prefix;
        this.message = message;
    }
}
