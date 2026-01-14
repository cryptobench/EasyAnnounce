package com.easyannounce.config;

import java.util.ArrayList;
import java.util.List;

public class ConfigData {
    public JoinMessagesConfig joinMessages = new JoinMessagesConfig();
    public List<ScheduledAnnouncement> scheduledAnnouncements = new ArrayList<>();

    public ConfigData() {
        // Add default announcements
        ScheduledAnnouncement tip = new ScheduledAnnouncement(
            "tip1",
            60,
            "{#55FF55}[Tip] ",
            "{#FFFFFF}Use /help to see available commands!"
        );
        scheduledAnnouncements.add(tip);
    }
}
