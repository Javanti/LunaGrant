package com.github.javanti.lunaGrant.util;

import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

public final class MySimpleLogger {

    private static final ConsoleCommandSender CONSOLE = Bukkit.getConsoleSender();
    private static final String PREFIX = "[LunaGrant] ";

    private MySimpleLogger(){}

    public static void logMessage(@NonNull String message, ChatColor chatColor, @NonNull CommandSender sender){
        message = chatColor == null ? PREFIX+message : chatColor+PREFIX+message;
        sender.sendMessage(message);
    }

    public static void logError(String message){
        logMessage(message, ChatColor.RED,CONSOLE);
    }

    public static void logDebug(String message){
        logMessage(message, ChatColor.GOLD,CONSOLE);
    }
    public static void logFine(String message){
        logMessage(message, ChatColor.GREEN,CONSOLE);
    }

    public static void logFine(@NonNull String message, @NonNull CommandSender sender){
        logMessage(message, ChatColor.GREEN,sender);
    }
}
