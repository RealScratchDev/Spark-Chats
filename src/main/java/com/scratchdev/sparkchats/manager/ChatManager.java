package com.scratchdev.sparkchats.manager;

import com.scratchdev.sparkchats.model.ChatChannel;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class ChatManager {

    private final JavaPlugin plugin;
    private final Map<String, ChatChannel> channelsByName = new LinkedHashMap<>();
    private final Map<String, ChatChannel> channelsByCommand = new HashMap<>();
    private final Map<UUID, ChatChannel> toggledPlayers = new HashMap<>();

    public ChatManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        channelsByName.clear();
        channelsByCommand.clear();
        toggledPlayers.clear();

        File file = new File(plugin.getDataFolder(), "chats.yml");
        if (!file.exists()) {
            plugin.saveResource("chats.yml", false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        for (String key : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(key);
            if (section == null) continue;

            String command = section.getString("command", key);
            String prefix = section.getString("prefix", "&7[" + key + "]");
            String permission = section.getString("permission", "spark.chat." + key);
            boolean enabled = section.getBoolean("enabled", true);

            ChatChannel channel = new ChatChannel(key, command, prefix, permission, enabled);
            channelsByName.put(key.toLowerCase(), channel);
            channelsByCommand.put(command.toLowerCase(), channel);
        }
    }

    public Collection<ChatChannel> getChannels() {
        return channelsByName.values();
    }

    public ChatChannel getChannelByCommand(String command) {
        return channelsByCommand.get(command.toLowerCase());
    }

    public ChatChannel getToggledChannel(UUID playerId) {
        return toggledPlayers.get(playerId);
    }

    public void setToggledChannel(UUID playerId, ChatChannel channel) {
        if (channel == null) {
            toggledPlayers.remove(playerId);
        } else {
            toggledPlayers.put(playerId, channel);
        }
    }

    public void removeToggle(UUID playerId) {
        toggledPlayers.remove(playerId);
    }
}
