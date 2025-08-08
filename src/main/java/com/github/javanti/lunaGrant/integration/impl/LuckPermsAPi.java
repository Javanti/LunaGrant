package com.github.javanti.lunaGrant.integration.impl;

import com.github.javanti.lunaGrant.integration.IntegrationPlugin;
import com.github.javanti.lunaGrant.integration.PermissionAPI;
import lombok.NonNull;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.group.GroupManager;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LuckPermsAPi implements IntegrationPlugin, PermissionAPI {
    private UserManager userManager;
    private GroupManager groupManager;

    @Override
    public boolean isEnabledAndExists() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("LuckPerms");
        if(plugin == null || !plugin.isEnabled()){
            return false;
        }
        RegisteredServiceProvider<LuckPerms> registration = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if(registration != null){
            LuckPerms api = registration.getProvider();
            userManager = api.getUserManager();
            groupManager = api.getGroupManager();
            return true;
        }
        return false;
    }

    @Override
    public boolean hasOrHigherGroup(@NonNull Player player, @NonNull String groupName) {
        Group givenGroup = groupManager.getGroup(groupName);
        if(givenGroup == null) return true;
        int giverRank = givenGroup.getWeight().orElse(0);
        User user = userManager.getUser(player.getUniqueId());
        Objects.requireNonNull(user, "User is null");
        for(Group group : user.getInheritedGroups(QueryOptions.defaultContextualOptions())) {
            int rank = group.getWeight().orElse(0);
            if(rank >= giverRank) return true;
        }
        return false;
    }

    @Override
    public List<String> getGroups(@NonNull Player player) {
        User user = userManager.getUser(player.getUniqueId());
        if(user == null) return new ArrayList<>();
        return user.getInheritedGroups(QueryOptions.defaultContextualOptions()).stream().map(Group::getName).toList();
    }
}
