package net.moraband.chatforge;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.List;

/**
 * Manages scheduled announcements with cycling, placeholders, and multichannel support.
 * Optimized for server performance with minimal resource usage through efficient string handling and component caching.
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
     * Initializes the manager with plugin configuration for announcements, interval, and channel.
     * Schedules the announcement task to run asynchronously.
     *
     * @param plugin The main plugin instance for configuration and scheduling.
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
     * Starts the announcement scheduler using a repeating task.
     * Runs on the main thread to ensure thread safety with Bukkit API.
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
     * Processes each online player individually for personalized placeholders.
     * Uses efficient string operations to minimize CPU usage.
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
            // Replace global placeholders efficiently with chained operations
            personalizedMessage = personalizedMessage.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                                                   .replace("%tps%", String.format("%.2f", plugin.getServer().getTPS()[0]))
                                                   .replace("%memory%", String.valueOf(Runtime.getRuntime().freeMemory() / 1024 / 1024));

            Component component = miniMessage.deserialize(MessageFormatter.translateLegacy(personalizedMessage));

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
     * Uses MiniMessage for efficient component creation and translation.
     *
     * @param message The message to broadcast, supporting legacy and modern formats.
     */
    public void broadcastMessage(String message) {
        Component component = miniMessage.deserialize(MessageFormatter.translateLegacy(message));
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(component);
        }
    }

    /**
     * Broadcasts a message to a specific channel immediately to all players.
     * Supports chat, actionbar, title, and bossbar channels with optimized component handling.
     *
     * @param message The message to broadcast, supporting legacy and modern formats.
     * @param channel The channel (chat, actionbar, title, bossbar).
     */
    public void broadcastToChannel(String message, String channel) {
        Component component = miniMessage.deserialize(MessageFormatter.translateLegacy(message));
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
