package com.scratchdev.sparkchats.model;

public class ChatChannel {

    private final String name;
    private final String command;
    private final String prefix;
    private final String permission;
    private final boolean enabled;

    public ChatChannel(String name, String command, String prefix, String permission, boolean enabled) {
        this.name = name;
        this.command = command;
        this.prefix = prefix;
        this.permission = permission;
        this.enabled = enabled;
    }

    public String getName() {
        return name;
    }

    public String getCommand() {
        return command;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getPermission() {
        return permission;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
