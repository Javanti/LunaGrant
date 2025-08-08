package com.github.javanti.lunaGrant.command;

import com.github.javanti.lunaGrant.config.LunaGrantConfig;
import com.github.javanti.lunaGrant.util.MySimpleLogger;
import com.github.javanti.lunaGrant.util.SimpleUtil;
import lombok.NonNull;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GrantAdminCMD extends AbstractCommand{
    @NonNull
    private final LunaGrantConfig config;

    public GrantAdminCMD(@NonNull String command, @NonNull JavaPlugin plugin, @NonNull LunaGrantConfig config) {
        super(command, plugin);
        this.config = config;
    }

    @Override
    public void execute(CommandSender sender, String command, String[] args) {
        if(args.length == 0){
            SimpleUtil.sendMessage(sender,config.getText("illegal-admin-args"));
            return;
        }
        if(args.length == 1){
            if(args[0].equalsIgnoreCase("help")) {
                SimpleUtil.sendMessage(sender,config.getText("grant-admin-help"));
                return;
            }
            if(args[0].equalsIgnoreCase("reload")) {
                config.reload();
                MySimpleLogger.logFine("конфиг перезагружен.",sender);
                return;
            }
        }
        SimpleUtil.sendMessage(sender,config.getText("illegal-admin-args"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NonNull CommandSender commandSender, @NonNull Command command, @NonNull String s, @NonNull String[] strings) {
        if(strings.length == 1){
            return List.of("help","reload");
        }
        return List.of();
    }
}
