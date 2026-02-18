package net.moraband.chatforge;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for formatting chat messages in ChatForge.
 * Handles translation of legacy Minecraft color codes and formatting to MiniMessage-compatible tags,
 * enabling seamless mixing of legacy (&c) and modern (<gradient>) formats.
 * Designed for performance with minimal resource usage.
 */
public class MessageFormatter {

    private static final Pattern HEX_PATTERN = Pattern.compile("&x(&[0-9a-fA-F]){6}");

    /**
     * Translates legacy color and formatting codes to MiniMessage tags, allowing mixing with modern syntax.
     * Processes color codes (&0-&f), formatting (&k-&r), and legacy hex (&x&f&f&0&0&0&0).
     * Modern MiniMessage tags (e.g., <gradient>) are left unchanged.
     * Uses efficient string replacements for speed.
     *
     * @param message The raw message string containing legacy or mixed formats.
     * @return The translated message string ready for MiniMessage deserialization.
     */
    public static String translateLegacy(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }

        // Build the result efficiently with StringBuilder
        StringBuilder sb = new StringBuilder(message.length() + 50); // Estimate extra space for tags

        // First, handle hex codes
        message = translateHex(message);

        // Then, replace color and formatting codes
        sb.append(message
                .replace("&0", "<black>")
                .replace("&1", "<dark_blue>")
                .replace("&2", "<dark_green>")
                .replace("&3", "<dark_aqua>")
                .replace("&4", "<dark_red>")
                .replace("&5", "<dark_purple>")
                .replace("&6", "<gold>")
                .replace("&7", "<gray>")
                .replace("&8", "<dark_gray>")
                .replace("&9", "<blue>")
                .replace("&a", "<green>")
                .replace("&b", "<aqua>")
                .replace("&c", "<red>")
                .replace("&d", "<light_purple>")
                .replace("&e", "<yellow>")
                .replace("&f", "<white>")
                .replace("&k", "<obfuscated>")
                .replace("&l", "<bold>")
                .replace("&m", "<strikethrough>")
                .replace("&n", "<underlined>")
                .replace("&o", "<italic>")
                .replace("&r", "<reset>"));

        return sb.toString();
    }

    /**
     * Converts legacy hex color format (&x&R&R&G&G&B&B) to MiniMessage hex format (<#RRGGBB>).
     * Handles case-insensitive hex digits.
     *
     * @param message The message containing potential legacy hex codes.
     * @return The message with hex codes translated.
     */
    private static String translateHex(String message) {
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer sb = new StringBuffer(message.length() + 10); // Buffer for replacements
        while (matcher.find()) {
            String match = matcher.group();
            // Extract hex digits: &x&A&B&C&D&E&F -> A B C D E F
            String hex = "#" + match.charAt(3) + match.charAt(5) + match.charAt(7) + match.charAt(9) + match.charAt(11) + match.charAt(13);
            matcher.appendReplacement(sb, "<" + hex.toLowerCase() + ">"); // Ensure lowercase for consistency
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
