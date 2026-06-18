package com.scratchdev.sparkchats;

import com.scratchdev.sparkchats.command.ChatCommand;
import com.scratchdev.sparkchats.command.ReloadCommand;
import com.scratchdev.sparkchats.listener.ChatListener;
import com.scratchdev.sparkchats.manager.ChatManager;
import com.scratchdev.sparkchats.manager.MessageManager;
import com.scratchdev.sparkchats.model.ChatChannel;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Constructor;

public final class SparkChats extends JavaPlugin {

    private ChatManager chatManager;
    private MessageManager messageManager;

    @Override
    public void onEnable() {
        chatManager = new ChatManager(this);
        chatManager.load();

        messageManager = new MessageManager(this);
        messageManager.load();

        registerCommand("creload", new ReloadCommand(this));
        registerChatCommands();
        registerListeners();

        getLogger().info("SparkChats has been enabled.");
    }

    @Override
    public void onDisable() {
    }

    public void reload() {
        unregisterChatCommands();
        chatManager.load();
        messageManager.load();
        registerChatCommands();
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    private void registerCommand(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command '" + name + "' is missing from plugin.yml");
            return;
        }

        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }

    private void registerChatCommands() {
        ChatCommand chatCommand = new ChatCommand(this);
        CommandMap commandMap = Bukkit.getCommandMap();

        for (ChatChannel channel : chatManager.getChannels()) {
            PluginCommand pluginCommand = createPluginCommand(channel.getCommand());
            if (pluginCommand == null) {
                getLogger().warning("Failed to create command for channel: " + channel.getName());
                continue;
            }

            pluginCommand.setExecutor(chatCommand);
            commandMap.register("sparkchats", pluginCommand);
        }
    }

    private void unregisterChatCommands() {
        CommandMap commandMap = Bukkit.getCommandMap();

        for (ChatChannel channel : chatManager.getChannels()) {
            commandMap.getKnownCommands().remove(channel.getCommand().toLowerCase());
            commandMap.getKnownCommands().remove("sparkchats:" + channel.getCommand().toLowerCase());
        }
    }

    private PluginCommand createPluginCommand(String name) {
        try {
            Constructor<PluginCommand> constructor = PluginCommand.class.getDeclaredConstructor(String.class, org.bukkit.plugin.Plugin.class);
            constructor.setAccessible(true);
            return constructor.newInstance(name, this);
        } catch (Exception e) {
            getLogger().severe("Failed to create plugincommand: " + e.getMessage());
            return null;
        }
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);
    }
}
