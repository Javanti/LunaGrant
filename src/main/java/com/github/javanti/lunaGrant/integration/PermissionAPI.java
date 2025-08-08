package com.github.javanti.lunaGrant.integration;

import lombok.NonNull;
import org.bukkit.entity.Player;

import java.util.List;

public interface PermissionAPI {
    boolean hasOrHigherGroup(@NonNull Player player, @NonNull String groupName);
    List<String> getGroups(@NonNull Player player);
}
