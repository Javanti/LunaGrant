package com.github.javanti.lunaGrant.integration.impl;

import com.github.javanti.lunaGrant.integration.IntegrationPlugin;
import com.github.javanti.lunaGrant.integration.PermissionAPI;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.tehkode.permissions.PermissionGroup;
import ru.tehkode.permissions.PermissionManager;
import ru.tehkode.permissions.PermissionUser;
import ru.tehkode.permissions.bukkit.PermissionsEx;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class PermissionExAPI implements IntegrationPlugin, PermissionAPI {
    @Override
    public boolean isEnabledAndExists() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("PermissionsEx");
        return plugin != null && plugin.isEnabled();

    }

    @Override
    public boolean hasOrHigherGroup(@NonNull Player player, @NonNull String groupName) {
        PermissionUser permissionUser = PermissionsEx.getUser(player);
        Objects.requireNonNull(permissionUser, "PermissionUser is null");

        PermissionManager permissionManager = PermissionsEx.getPermissionManager();
        PermissionGroup givenGroup = permissionManager.getGroup(groupName);
        PermissionGroup[] groups = permissionUser.getGroups();
        for (PermissionGroup group : groups) {
            if(group.getRank() >= givenGroup.getRank()) return true;
        }
        return false;

    }
    @Override
    public List<String> getGroups(@NonNull Player player) {
        PermissionUser permissionUser = PermissionsEx.getUser(player);
        Objects.requireNonNull(permissionUser, "PermissionUser is null");
        return Arrays.asList(permissionUser.getGroupNames());
    }
}
