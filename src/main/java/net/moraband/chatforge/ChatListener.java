package net.moraband.chatforge;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Listener for player chat events to format messages with MiniMessage, supporting both modern tags and legacy color codes,
 * and handling smart mentions.
 *
 * Supports:
 * - Modern Hex colors: <#ff0000>text
 * - Gradients: <gradient:#ff0000:#0000ff>text</gradient>
 * - Legacy codes: &4text (dark red), &lbold, etc.
 * - Mentions: @playername (highlights and pings), @staff (alerts staff)
 */
public class ChatListener implements Listener {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final LegacyComponentSerializer legacySerializer = LegacyComponentSerializer.legacyAmpersand();
    private final Pattern mentionPattern = Pattern.compile("@(\\w+)");

    /**
     * Handles player chat events by formatting the message with MiniMessage (including legacy support),
     * processing mentions, and broadcasting it.
     *
     * @param event The AsyncPlayerChatEvent
     */
    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        Component playerName = sender.displayName();
        String message = event.getMessage();

        Component formattedMessage;
        if (message.contains("&")) {
            // Use legacy serializer for & codes
            formattedMessage = legacySerializer.deserialize(message);
        } else {
            // Use MiniMessage for modern tags
            formattedMessage = miniMessage.deserialize(message);
        }

        // Process mentions
        formattedMessage = processMentions(formattedMessage, sender);

        Component fullMessage = playerName.append(Component.text(": ")).append(formattedMessage);
        event.setMessage(""); // Clear the original message
        event.setFormat(""); // Use custom format
        sender.getServer().broadcast(fullMessage);
        event.setCancelled(true); // Prevent default broadcasting
    }

    /**
     * Processes mentions in the message, highlighting and pinging players.
     * @param message The formatted message component
     * @param sender The sender player
     * @return The message with mentions processed
     */
    private Component processMentions(Component message, Player sender) {
        String plainMessage = LegacyComponentSerializer.legacySection().serialize(message);
        Matcher matcher = mentionPattern.matcher(plainMessage);

        while (matcher.find()) {
            String mention = matcher.group(1);
            if (mention.equalsIgnoreCase("staff")) {
                // Alert all staff
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.hasPermission("chatforge.staff")) {
                        player.playSound(Sound.sound(org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, Sound.Source.PLAYER, 1.0f, 1.0f));
                    }
                }
                // Highlight @staff in gold
                message = message.replaceText(TextReplacementConfig.builder()
                        .matchLiteral("@staff")
                        .replacement(Component.text("@staff", NamedTextColor.GOLD))
                        .build());
            } else {
                // Check for player mention
                Player target = Bukkit.getPlayerExact(mention);
                if (target != null && target != sender) {
                    target.playSound(Sound.sound(org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, Sound.Source.PLAYER, 1.0f, 1.0f));
                    // Highlight @playername in yellow
                    message = message.replaceText(TextReplacementConfig.builder()
                            .matchLiteral("@" + mention)
                            .replacement(Component.text("@" + mention, NamedTextColor.YELLOW))
                            .build());
                }
            }
        }
        return message;
    }
}
