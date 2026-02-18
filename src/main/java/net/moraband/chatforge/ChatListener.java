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
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.eclipse.sisu.Priority;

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
 *
 * Optimized for performance with minimal resource usage.
 */
public class ChatListener implements Listener {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final Pattern mentionPattern = Pattern.compile("@(\\w+)");
    private final boolean enable_mentions;
    private final boolean enable_chat_override;
    private final boolean enable_papi_chat;
    private final String chatFormat;

    /**
     * Constructor for ChatListener with toggles.
     *
     * @param enable_mentions Whether to process mentions.
     * @param enable_chat_override Whether to override chat formatting.
     * @param enable_papi_chat Whether to apply PAPI placeholders in chat.
     * @param chatFormat The custom chat format string.
     */
    public ChatListener(boolean enable_mentions, boolean enable_chat_override, boolean enable_papi_chat, String chatFormat) {
        this.enable_mentions = enable_mentions;
        this.enable_chat_override = enable_chat_override;
        this.enable_papi_chat = enable_papi_chat;
        this.chatFormat = chatFormat;
    }

    /**
     * Handles player chat events by formatting the message with MiniMessage (including legacy support),
     * processing mentions, and broadcasting it.
     * Ensures low latency by using efficient string translation and component manipulation.
     *
     * @param event The AsyncPlayerChatEvent triggered by player input.
     */

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (!enable_chat_override) {
            return; // Let other plugins handle if override is disabled
        }

        Player sender = event.getPlayer();
        String message = event.getMessage();

        // Apply basic placeholders
        String formattedChat = chatFormat.replace("%username%", sender.getName()).replace("%message%", message);

        // Apply PAPI placeholders if enabled
        if (enable_papi_chat && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                Class<?> clazz = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                java.lang.reflect.Method method = clazz.getMethod("setPlaceholders", Player.class, String.class);
                formattedChat = (String) method.invoke(null, sender, formattedChat);
            } catch (Exception e) {
                // Ignore errors
            }
        }

        Component component = miniMessage.deserialize(MessageFormatter.translateLegacy(formattedChat));

        // Process mentions if enabled
        if (enable_mentions) {
            component = processMentions(component, sender);
        }

        event.setMessage("");
        event.setFormat("");
        sender.getServer().broadcast(component);
        event.setCancelled(true);
    }

    /**
     * Processes mentions in the message, highlighting and pinging players or staff.
     * Uses regex for efficient pattern matching and component replacement to avoid string rebuilding.
     *
     * @param message The formatted message component after translation.
     * @param sender The player who sent the message.
     * @return The message component with mentions processed.
     */
    private Component processMentions(Component message, Player sender) {
        String serializedText = LegacyComponentSerializer.legacySection().serialize(message);
        Matcher matcher = mentionPattern.matcher(serializedText);

        while (matcher.find()) {
            String mentionText = matcher.group(1);
            if (mentionText.equalsIgnoreCase("staff")) {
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
                Player target = Bukkit.getPlayerExact(mentionText);
                if (target != null && target != sender) {
                    target.playSound(Sound.sound(org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, Sound.Source.PLAYER, 1.0f, 1.0f));
                    // Highlight @playername in yellow
                    message = message.replaceText(TextReplacementConfig.builder()
                            .matchLiteral("@" + mentionText)
                            .replacement(Component.text("@" + mentionText, NamedTextColor.YELLOW))
                            .build());
                }
            }
        }
        return message;
    }
}
