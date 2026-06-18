package com.scratchdev.sparkchats.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Map;
import java.util.regex.Pattern;

public final class ColorUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
            Map.entry('0', "<black>"),
            Map.entry('1', "<dark_blue>"),
            Map.entry('2', "<dark_green>"),
            Map.entry('3', "<dark_aqua>"),
            Map.entry('4', "<dark_red>"),
            Map.entry('5', "<dark_purple>"),
            Map.entry('6', "<gold>"),
            Map.entry('7', "<gray>"),
            Map.entry('8', "<dark_gray>"),
            Map.entry('9', "<blue>"),
            Map.entry('a', "<green>"),
            Map.entry('b', "<aqua>"),
            Map.entry('c', "<red>"),
            Map.entry('d', "<light_purple>"),
            Map.entry('e', "<yellow>"),
            Map.entry('f', "<white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"),
            Map.entry('r', "<reset>")
    );

    private ColorUtil() {
    }

    public static String toMiniMessage(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String withHex = HEX_PATTERN.matcher(input).replaceAll("<#$1>");

        StringBuilder result = new StringBuilder(withHex.length());
        for (int i = 0; i < withHex.length(); i++) {
            char c = withHex.charAt(i);
            if (c == '&' && i + 1 < withHex.length()) {
                String tag = LEGACY_TAGS.get(Character.toLowerCase(withHex.charAt(i + 1)));
                if (tag != null) {
                    result.append(tag);
                    i++;
                    continue;
                }
            }
            result.append(c);
        }
        return result.toString();
    }

    public static Component parse(String template, Map<String, String> placeholders) {
        if (template == null) {
            return Component.empty();
        }

        String converted = toMiniMessage(template);
        TagResolver.Builder resolver = TagResolver.builder();

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            String key = entry.getKey();
            converted = converted.replace("%" + key + "%", "<" + key + ">");
            resolver.resolver(Placeholder.unparsed(key, entry.getValue() == null ? "" : entry.getValue()));
        }

        return MINI_MESSAGE.deserialize(converted, resolver.build());
    }

    public static Component parse(String template) {
        return MINI_MESSAGE.deserialize(toMiniMessage(template));
    }
}
