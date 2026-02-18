package net.moraband.chatforge.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.moraband.chatforge.AnnouncementManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import net.moraband.chatforge.MessageFormatter;

import java.util.Collections;
import java.util.List;

/**
 * Handles the /broadcast command.
 */
public class BroadcastCommand implements CommandExecutor, TabCompleter {

    private final AnnouncementManager announcementManager;
    private final String adminPermission;
    private final String broadcastPrefix;
    private final MiniMessage miniMessage;

    public BroadcastCommand(AnnouncementManager announcementManager, String adminPermission, String broadcastPrefix, MiniMessage miniMessage) {
        this.announcementManager = announcementManager;
        this.adminPermission = adminPermission;
        this.broadcastPrefix = broadcastPrefix;
        this.miniMessage = miniMessage;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(adminPermission)) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("Usage: /broadcast <message>");
            return true;
        }
        String message = String.join(" ", args);
        Component component = miniMessage.deserialize(MessageFormatter.translateLegacy(message));
        Component prefixComponent = miniMessage.deserialize(broadcastPrefix);
        Component fullComponent = prefixComponent.append(component);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(fullComponent);
        }
        sender.sendMessage("Message broadcasted!");
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return Collections.emptyList();
    }
}
