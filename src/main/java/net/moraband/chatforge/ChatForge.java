package net.moraband.chatforge;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;
import net.moraband.chatforge.commands.HexCommand;

/**
 * Main class for ChatForge plugin.
 * Provides chat formatting with Hex colors and gradients, and scheduled announcements.
 */
public final class ChatForge extends JavaPlugin {

    private AnnouncementManager announcementManager;
    private String adminPermission;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    /**
     * Called when the plugin is enabled.
     */
    @Override
    public void onEnable() {
        // Save default config
        saveDefaultConfig();

        // Load config values
        adminPermission = getConfig().getString("admin-permission", "chatforge.admin");
        boolean enable_mentions = getConfig().getBoolean("enable_mentions", true);
        boolean enable_hex_commands = getConfig().getBoolean("enable_hex_commands", true);
        boolean enable_announcements = getConfig().getBoolean("enable_announcements", true);
        boolean enable_chat_override = getConfig().getBoolean("enable_chat_override", false);
        boolean enable_papi_chat = getConfig().getBoolean("enable_papi_chat", false);
        boolean enable_announcement_ping = getConfig().getBoolean("enable_announcement_ping", true);
        String announcement_prefix = getConfig().getString("announcement_prefix", "<yellow><bold>★ </bold></yellow>");
        String broadcast_prefix = getConfig().getString("broadcast_prefix", "<gold><bold>★ </bold></gold>");
        String chat_format = getConfig().getString("chat_format", "<gray>%username%</gray>: %message%");

        // Register chat listener
        getServer().getPluginManager().registerEvents(new ChatListener(enable_mentions, enable_chat_override, enable_papi_chat, chat_format), this);

        // Initialize announcement manager
        announcementManager = new AnnouncementManager(this, enable_announcements, enable_announcement_ping, announcement_prefix);

        // Register commands
        getCommand("setannouncement").setExecutor(new net.moraband.chatforge.commands.SetAnnouncementCommand(adminPermission));
        getCommand("broadcast").setExecutor(new net.moraband.chatforge.commands.BroadcastCommand(announcementManager, adminPermission, broadcast_prefix, miniMessage));
        HexCommand hexCommand = new HexCommand(adminPermission, miniMessage, enable_hex_commands);
        getCommand("hex").setExecutor(hexCommand);
        getCommand("hex").setTabCompleter(hexCommand);

        getLogger().info("ChatForge has been enabled!");
    }

    /**
     * Called when the plugin is disabled.
     */
    @Override
    public void onDisable() {
        getLogger().info("ChatForge has been disabled!");
    }
}
