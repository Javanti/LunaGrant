package com.github.javanti.lunaGrant.command;


import lombok.NonNull;
import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;


public abstract class AbstractCommand implements CommandExecutor, TabCompleter {
    protected AbstractCommand(@NonNull String command, @NonNull JavaPlugin plugin) {
        PluginCommand pluginCommand = plugin.getCommand(command);
        if (pluginCommand != null) {
            pluginCommand.setExecutor(this);
            pluginCommand.setTabCompleter(this);
        }
    }

    public abstract void execute(CommandSender sender, String command, String[] args);

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @Nullable String[] args) {
        execute(sender, label, args);
        return true;
    }
}