package com.easyannounce.util;

import com.hypixel.hytale.server.core.Message;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorParser {

    // Pattern matches hex colors {#RRGGBB}, bold tags {bold}/{/bold}, italic tags {italic}/{/italic}
    private static final Pattern TAG_PATTERN = Pattern.compile(
        "\\{#([0-9A-Fa-f]{6})\\}|\\{(bold|/bold|italic|/italic)\\}"
    );
    private static final Color DEFAULT_COLOR = new Color(255, 255, 255);

    /**
     * Parses a message string with color codes, formatting tags, and newlines.
     * Returns a list of Message objects (one per line).
     *
     * Supported syntax:
     * - {#RRGGBB} - Set color using hex code
     * - {bold} / {/bold} - Enable/disable bold
     * - {italic} / {/italic} - Enable/disable italic
     * - {nl} - Line break (creates separate messages)
     * - {player} or {username} - Replaced via replacePlaceholders()
     */
    public static List<Message> parseMultiLine(String input) {
        List<Message> lines = new ArrayList<>();

        if (input == null || input.isEmpty()) {
            lines.add(Message.raw(""));
            return lines;
        }

        // Handle newline tag: convert {nl} to actual newlines
        String processed = input.replace("{nl}", "\n");

        // Split by newlines
        String[] lineStrings = processed.split("\n", -1);

        for (String line : lineStrings) {
            lines.add(parseLine(line));
        }

        return lines;
    }

    /**
     * Parses a single line (no newlines) into a Message with colors and formatting.
     */
    public static Message parse(String input) {
        if (input == null || input.isEmpty()) {
            return Message.raw("");
        }

        // Handle newline tag for single message (join with space)
        String processed = input.replace("{nl}", " ");

        return parseLine(processed);
    }

    /**
     * Internal method to parse a single line with colors and formatting.
     */
    private static Message parseLine(String input) {
        if (input == null || input.isEmpty()) {
            return Message.raw("");
        }

        List<MessageSegment> segments = new ArrayList<>();
        Matcher matcher = TAG_PATTERN.matcher(input);

        int lastEnd = 0;
        Color currentColor = DEFAULT_COLOR;
        boolean bold = false;
        boolean italic = false;

        while (matcher.find()) {
            // Add text before this tag
            if (matcher.start() > lastEnd) {
                String text = input.substring(lastEnd, matcher.start());
                if (!text.isEmpty()) {
                    segments.add(new MessageSegment(text, currentColor, bold, italic));
                }
            }

            // Check what matched
            String hexCode = matcher.group(1);
            String formatTag = matcher.group(2);

            if (hexCode != null) {
                // Hex color tag
                currentColor = parseHexColor(hexCode);
            } else if (formatTag != null) {
                // Formatting tag
                switch (formatTag.toLowerCase()) {
                    case "bold" -> bold = true;
                    case "/bold" -> bold = false;
                    case "italic" -> italic = true;
                    case "/italic" -> italic = false;
                }
            }

            lastEnd = matcher.end();
        }

        // Add remaining text
        if (lastEnd < input.length()) {
            String text = input.substring(lastEnd);
            if (!text.isEmpty()) {
                segments.add(new MessageSegment(text, currentColor, bold, italic));
            }
        }

        // Build the message
        if (segments.isEmpty()) {
            return Message.raw("");
        }

        MessageSegment first = segments.get(0);
        Message result = Message.raw(first.text).color(first.color);
        if (first.bold) result = result.bold(true);
        if (first.italic) result = result.italic(true);

        for (int i = 1; i < segments.size(); i++) {
            MessageSegment seg = segments.get(i);
            Message part = Message.raw(seg.text).color(seg.color);
            if (seg.bold) part = part.bold(true);
            if (seg.italic) part = part.italic(true);
            result = result.insert(part);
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

    /**
     * Replaces placeholders in a message string.
     * Supports: {player}, {username}
     */
    public static String replacePlaceholders(String message, String playerName) {
        return message
            .replace("{player}", playerName)
            .replace("{username}", playerName);
    }

    private static class MessageSegment {
        final String text;
        final Color color;
        final boolean bold;
        final boolean italic;

        MessageSegment(String text, Color color, boolean bold, boolean italic) {
            this.text = text;
            this.color = color;
            this.bold = bold;
            this.italic = italic;
        }
    }
}
