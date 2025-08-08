package com.github.javanti.lunaGrant.command;

import com.github.javanti.lunaGrant.config.LunaGrantConfig;
import com.github.javanti.lunaGrant.manager.PrivilegeManager;
import com.github.javanti.lunaGrant.module.PlayerGroup;
import com.github.javanti.lunaGrant.util.SimpleUtil;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GrantCMD extends AbstractCommand{
    @NonNull
    private final LunaGrantConfig config;
    @NonNull
    private final PrivilegeManager privilegeManager;

    public GrantCMD(@NonNull String command, @NonNull JavaPlugin plugin, @NonNull LunaGrantConfig config, @NonNull PrivilegeManager privilegeManager) {
        super(command, plugin);
        this.config = config;
        this.privilegeManager = privilegeManager;
    }

    @Override
    public void execute(CommandSender sender, String command, String[] args) {
        if(args.length == 0){
            SimpleUtil.sendMessage(sender,config.getText("illegal-args"));
            return;
        }
        if(!(sender instanceof Player player)) return;
        if(args.length == 1){
            if(args[0].equalsIgnoreCase("list")){
                privilegeManager.sendListInfo(player);
                return;
            }
            if(args[0].equalsIgnoreCase("help")){
                SimpleUtil.sendMessage(player,config.getText("grant-help"));
                return;
            }
        }

        if(args.length == 2){
            Player target = Bukkit.getPlayer(args[0]);
            if(target == null){
                SimpleUtil.sendMessage(player,config.getText("player-not-online"));
                return;
            }
            String groupName = args[1];
            if(privilegeManager.hasGroupOrHigher(target,groupName)){
                SimpleUtil.sendMessage(player,config.getText("already-has-privilege"));
                return;
            }
            if(privilegeManager.hasCooldown(player,groupName)){
                SimpleUtil.sendMessage(player,config.getText("privilege-on-cooldown"));
                return;
            }

            privilegeManager.giveGroup(player,target,groupName);
            SimpleUtil.sendMessage(player,config.getText("privilege-added"));
            return;
        }
        SimpleUtil.sendMessage(sender,config.getText("illegal-args"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NonNull CommandSender commandSender, @NonNull Command command, @NonNull String s, @NonNull String[] strings) {
        if(!(commandSender instanceof Player player)) return List.of();
        if(strings.length == 1){
            List<String> list = new ArrayList<>(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
            list.add("list");
            list.add("help");
            return list;
        }
        if(strings.length == 2 && (!strings[0].equalsIgnoreCase("help") && !strings[0].equalsIgnoreCase("list"))){
            Collection<PlayerGroup> privileges = privilegeManager.getActiveGroups(player);
            return privileges.stream().map(playerGroup ->  playerGroup.getSettings().name()).toList();
        }
        return Collections.emptyList();

    }
}
