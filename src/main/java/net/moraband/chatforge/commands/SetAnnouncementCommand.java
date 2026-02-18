package net.moraband.chatforge.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Handles the deprecated /setannouncement command.
 */
public class SetAnnouncementCommand implements CommandExecutor, TabCompleter {

    private final String adminPermission;

    public SetAnnouncementCommand(String adminPermission) {
        this.adminPermission = adminPermission;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(adminPermission)) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        // This command is deprecated, use config.yml instead
        sender.sendMessage("Please edit announcements in config.yml and reload the plugin.");
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return Collections.emptyList();
    }
}
