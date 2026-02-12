package net.moraband.chatforge;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * Main class for ChatForge plugin.
 * Provides chat formatting with Hex colors and gradients, and scheduled announcements.
 */
public final class ChatForge extends JavaPlugin {

    private AnnouncementManager announcementManager;
    private String adminPermission;

    /**
     * Called when the plugin is enabled.
     */
    @Override
    public void onEnable() {
        // Save default config
        saveDefaultConfig();

        // Load admin permission from config
        adminPermission = getConfig().getString("admin-permission", "chatforge.admin");

        // Register chat listener
        getServer().getPluginManager().registerEvents(new ChatListener(), this);

        // Initialize announcement manager
        announcementManager = new AnnouncementManager(this);

        getLogger().info("ChatForge has been enabled!");
    }

    /**
     * Called when the plugin is disabled.
     */
    @Override
    public void onDisable() {
        getLogger().info("ChatForge has been disabled!");
    }

    /**
     * Handles commands.
     * @param sender The command sender
     * @param command The command
     * @param label The label
     * @param args The arguments
     * @return True if the command was handled
     */
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (command.getName().equalsIgnoreCase("setannouncement")) {
            if (!sender.hasPermission(adminPermission)) {
                sender.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            // This command is deprecated, use config.yml instead
            sender.sendMessage("§ePlease edit announcements in config.yml and reload the plugin.");
            return true;
        } else if (command.getName().equalsIgnoreCase("broadcast")) {
            if (!sender.hasPermission(adminPermission)) {
                sender.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            if (args.length == 0) {
                sender.sendMessage("§eUsage: /broadcast <message>");
                return true;
            }
            String message = String.join(" ", args);
            announcementManager.broadcastMessage(message);
            sender.sendMessage("§aMessage broadcasted!");
            return true;
        } else if (command.getName().equalsIgnoreCase("hex")) {
            if (!sender.hasPermission(adminPermission)) {
                sender.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            if (args.length >= 1 && args[0].equalsIgnoreCase("generate")) {
                if (args.length < 4) {
                    sender.sendMessage("§eUsage: /hex generate <color1> <color2> <text>");
                    return true;
                }
                String color1 = args[1];
                String color2 = args[2];
                String text = String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length));
                String gradient = "<gradient:" + color1 + ":" + color2 + ">" + text + "</gradient>";
                sender.sendMessage("§aGenerated gradient: " + gradient);
                return true;
            }
        }
        return false;
    }}
