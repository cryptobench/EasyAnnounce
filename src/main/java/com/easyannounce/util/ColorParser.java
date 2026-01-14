package com.easyannounce.util;

import com.hypixel.hytale.server.core.Message;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorParser {

    private static final Pattern HEX_PATTERN = Pattern.compile("\\{#([0-9A-Fa-f]{6})\\}");
    private static final Color DEFAULT_COLOR = new Color(255, 255, 255);

    public static Message parse(String input) {
        if (input == null || input.isEmpty()) {
            return Message.raw("");
        }

        List<MessageSegment> segments = new ArrayList<>();
        Matcher matcher = HEX_PATTERN.matcher(input);

        int lastEnd = 0;
        Color currentColor = DEFAULT_COLOR;

        while (matcher.find()) {
            if (matcher.start() > lastEnd) {
                String text = input.substring(lastEnd, matcher.start());
                if (!text.isEmpty()) {
                    segments.add(new MessageSegment(text, currentColor));
                }
            }

            String hexCode = matcher.group(1);
            currentColor = parseHexColor(hexCode);
            lastEnd = matcher.end();
        }

        if (lastEnd < input.length()) {
            String text = input.substring(lastEnd);
            if (!text.isEmpty()) {
                segments.add(new MessageSegment(text, currentColor));
            }
        }

        if (segments.isEmpty()) {
            return Message.raw(input).color(DEFAULT_COLOR);
        }

        Message result = Message.raw(segments.get(0).text).color(segments.get(0).color);

        for (int i = 1; i < segments.size(); i++) {
            MessageSegment seg = segments.get(i);
            result = result.insert(Message.raw(seg.text).color(seg.color));
        }

        return result;
    }

    private static Color parseHexColor(String hex) {
        try {
            int r = Integer.parseInt(hex.substring(0, 2), 16);
            int g = Integer.parseInt(hex.substring(2, 4), 16);
            int b = Integer.parseInt(hex.substring(4, 6), 16);
            return new Color(r, g, b);
        } catch (Exception e) {
            return DEFAULT_COLOR;
        }
    }

    public static String replacePlaceholders(String message, String playerName) {
        return message.replace("{player}", playerName);
    }

    private static class MessageSegment {
        final String text;
        final Color color;

        MessageSegment(String text, Color color) {
            this.text = text;
            this.color = color;
        }
    }
}
