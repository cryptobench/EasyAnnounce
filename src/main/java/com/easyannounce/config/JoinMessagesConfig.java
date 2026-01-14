package com.easyannounce.config;

import java.util.ArrayList;
import java.util.List;

public class JoinMessagesConfig {
    public boolean enabled = true;
    public String prefix = "{#55FF55}[Welcome] ";
    public List<String> messages = new ArrayList<>();

    public JoinMessagesConfig() {
        messages.add("{#FFFF55}Welcome {player} to the server!");
    }
}
