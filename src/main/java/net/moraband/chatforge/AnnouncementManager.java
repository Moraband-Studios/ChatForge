package net.moraband.chatforge;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.List;

/**
 * Manages scheduled announcements with cycling, placeholders, and multi-channel support.
 */
public class AnnouncementManager {

    private final JavaPlugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final List<String> announcements;
    private final long intervalTicks;
    private final String channel;
    private int currentIndex = 0;

    /**
     * Constructor for AnnouncementManager.
     * @param plugin The main plugin instance
     */
    public AnnouncementManager(JavaPlugin plugin) {
        this.plugin = plugin;
        FileConfiguration config = plugin.getConfig();
        this.announcements = config.getStringList("announcements");
        this.intervalTicks = config.getInt("announcement-interval", 5) * 1200L; // Convert minutes to ticks
        this.channel = config.getString("channel", "chat").toLowerCase();

        startScheduler();
    }

    /**
     * Starts the announcement scheduler.
     */
    private void startScheduler() {
        new BukkitRunnable() {
            @Override
            public void run() {
                sendNextAnnouncement();
            }
        }.runTaskTimer(plugin, intervalTicks, intervalTicks);
    }

    /**
     * Sends the next announcement in the cycle, supporting channels and PAPI placeholders.
     */
    private void sendNextAnnouncement() {
        if (announcements.isEmpty()) return;

        String rawMessage = announcements.get(currentIndex);

        // Check if PAPI is present
        boolean papiEnabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");

        for (Player player : Bukkit.getOnlinePlayers()) {
            String personalizedMessage = rawMessage;
            if (papiEnabled) {
                try {
                    // Use reflection to call PlaceholderAPI.setPlaceholders
                    Class<?> placeholderAPIClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                    java.lang.reflect.Method method = placeholderAPIClass.getMethod("setPlaceholders", org.bukkit.entity.Player.class, String.class);
                    personalizedMessage = (String) method.invoke(null, player, rawMessage);
                } catch (Exception e) {
                    // Fallback if PAPI not available or error
                    personalizedMessage = rawMessage;
                }
            }
            // Replace global placeholders
            personalizedMessage = personalizedMessage.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                                                   .replace("%tps%", String.format("%.2f", plugin.getServer().getTPS()[0]))
                                                   .replace("%memory%", String.valueOf(Runtime.getRuntime().freeMemory() / 1024 / 1024));

            Component component = miniMessage.deserialize(personalizedMessage);

            switch (channel) {
                case "chat":
                    player.sendMessage(component);
                    break;
                case "actionbar":
                    player.sendActionBar(component);
                    break;
                case "title":
                    Title title = Title.title(Component.empty(), component, Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(3), Duration.ofSeconds(1)));
                    player.showTitle(title);
                    break;
                case "bossbar":
                    BossBar bossBar = BossBar.bossBar(component, 1.0f, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);
                    player.showBossBar(bossBar);
                    // Hide after 5 seconds
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            player.hideBossBar(bossBar);
                        }
                    }.runTaskLater(plugin, 100L); // 5 seconds
                    break;
            }
        }

        currentIndex = (currentIndex + 1) % announcements.size();
    }

    /**
     * Broadcasts a custom message immediately to all players.
     * @param message The message to broadcast
     */
    public void broadcastMessage(String message) {
        Component component = miniMessage.deserialize(message);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(component);
        }
    }

    /**
     * Broadcasts a message to a specific channel.
     * @param message The message
     * @param channel The channel (chat, actionbar, etc.)
     */
    public void broadcastToChannel(String message, String channel) {
        Component component = miniMessage.deserialize(message);
        for (Player player : Bukkit.getOnlinePlayers()) {
            switch (channel.toLowerCase()) {
                case "chat":
                    player.sendMessage(component);
                    break;
                case "actionbar":
                    player.sendActionBar(component);
                    break;
                case "title":
                    Title title = Title.title(Component.empty(), component, Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(3), Duration.ofSeconds(1)));
                    player.showTitle(title);
                    break;
                case "bossbar":
                    BossBar bossBar = BossBar.bossBar(component, 1.0f, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);
                    player.showBossBar(bossBar);
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            player.hideBossBar(bossBar);
                        }
                    }.runTaskLater(plugin, 100L);
                    break;
            }
        }
    }
}
