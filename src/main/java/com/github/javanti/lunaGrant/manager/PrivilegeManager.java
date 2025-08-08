package com.github.javanti.lunaGrant.manager;

import com.github.codelomer.configprotection.api.ConfigChecker;
import com.github.codelomer.configprotection.model.params.impl.ConfigNumberParams;
import com.github.javanti.lunaGrant.config.LunaGrantConfig;
import com.github.javanti.lunaGrant.integration.PermissionAPI;
import com.github.javanti.lunaGrant.module.PlayerGroup;
import com.github.javanti.lunaGrant.module.GroupSettings;
import com.github.javanti.lunaGrant.util.ColorUtilities;
import com.github.javanti.lunaGrant.util.ConfigFile;
import com.github.javanti.lunaGrant.util.Cooldown;
import com.github.javanti.lunaGrant.util.SimpleUtil;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.stream.Collectors;

public class PrivilegeManager {
    private final static String DATA_PATH = "data.yml";
    @NonNull
    private final LunaGrantConfig config;
    private final ConfigFile dataFile;
    @NonNull
    private final Cooldown cooldownExecutor;
    @NonNull
    private final PermissionAPI permissionAPI;
    private final ConfigChecker configChecker;

    public PrivilegeManager(@NonNull LunaGrantConfig config, @NonNull JavaPlugin plugin, @NonNull Cooldown cooldownExecutor, @NonNull PermissionAPI permissionAPI) {
        this.config = config;
        dataFile = new ConfigFile(plugin, DATA_PATH);
        this.cooldownExecutor = cooldownExecutor;
        this.permissionAPI = permissionAPI;
        dataFile.saveConfig();
        configChecker = new ConfigChecker(plugin,DATA_PATH);
    }

    public boolean hasGroupOrHigher(@NonNull Player player, @NonNull String groupName) {
        return permissionAPI.hasOrHigherGroup(player,groupName);
    }



    public boolean hasCooldown(@NonNull Player player, @NonNull String groupName) {
        return getPlayerGroups(player).stream()
                .map(config::getGroupSettings)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .anyMatch(settings -> settings.name().equalsIgnoreCase(groupName) &&
                        isCooldownActive(player.getName(), settings));
    }

    public void giveGroup(@NonNull Player player, @NonNull Player target, @NonNull String groupName) {
        getPlayerGroups(player).stream()
                .map(config::getGroupSettings)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .filter(settings -> settings.name().equalsIgnoreCase(groupName))
                .map(settings -> getGiveGroup(player.getName(), settings))
                .forEach(playerGroup -> {
                    executeGiveGroupCommand(target, playerGroup);
                    Bukkit.broadcastMessage(playerGroup.getSettings().broadcastMessage()
                            .replace("{PLAYER}", player.getName())
                            .replace("{TARGET}", target.getName()));
                });
    }

    public Collection<PlayerGroup> getActiveGroups(@NonNull Player player) {
        return getPlayerGroups(player).stream()
                .map(config::getGroupSettings)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .map(settings -> getGiveGroup(player.getName(), settings))
                .filter(PlayerGroup::isActive)
                .collect(Collectors.toList());
    }

    private boolean isCooldownActive(@NonNull String playerName, GroupSettings settings) {
        PlayerGroup playerGroup = getGiveGroup(playerName, settings);
        playerGroup.update();  // Обновляем данные
        return !playerGroup.isActive();  // Проверяем, активен ли таймер
    }


    private void executeGiveGroupCommand(@NonNull Player target, PlayerGroup playerGroup) {
        String giveCommand = playerGroup.getSettings().giveCommandFormat().replace("{PLAYER}", target.getName());
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), giveCommand);
        playerGroup.distractCount();
        playerGroup.update();

    }

    private PlayerGroup getGiveGroup(@NonNull String playerName, GroupSettings settings) {
        ConfigurationSection section = dataFile.getConfig();

        // Использование ConfigChecker для проверки значений
        Long cooldown = configChecker.checkLong(new ConfigNumberParams<Long>(section, playerName + "." + settings.getFullName() + ".cooldown").setLogErrors(false));
        Integer count = configChecker.checkInt(new ConfigNumberParams<Integer>(section, playerName + "." + settings.getFullName() + ".count").setLogErrors(false));

        return new PlayerGroup(playerName, settings, count, cooldown, dataFile, cooldownExecutor);
    }


    public void sendListInfo(@NonNull Player player) {
        String listInfoFormat = config.getText("info-list.list-format","");
        String updateFormat = config.getText("info-list.update-format","");
        String timeFormat = config.getText("info-list.time-format","ss:mm:hh:dd");
        List<String> text = config.getText("info-list.text");
        List<PlayerGroup> playerGroups =  getPlayerGroups(player).stream()
                .map(config::getGroupSettings)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .map(settings -> getGiveGroup(player.getName(), settings)).toList();
        List<String> formattedInfoList = new ArrayList<>();

        int number = 1;
        for (PlayerGroup group : playerGroups) {
            String privilegeName = group.getSettings().displayName();
            long cooldown = group.getCooldown();
            int count = group.getCurrentCount();
            formattedInfoList.add(listInfoFormat.replace("{NUMBER}", String.valueOf(number))
                    .replace("{PRIVILEGE}", privilegeName)
                    .replace("{COUNT}", String.valueOf(count))
                    .replace("<<update-format>>",!group.isActive()? updateFormat.replace("<<time-format>>", SimpleUtil.parseTime(cooldown, timeFormat)) : ""));
            number++;
        }

        text.forEach(line ->
                player.sendMessage(ColorUtilities
                        .toColorText(line
                                .replace("<<list-format>>", String.join("\n", formattedInfoList))
                        )));
    }

    public void saveData() {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            for (String playerGroupName : getPlayerGroups(onlinePlayer)) {
                for (GroupSettings settings : config.getGroupSettings(playerGroupName)) {
                    PlayerGroup playerGroup = getGiveGroup(onlinePlayer.getName(), settings);
                    playerGroup.saveData();
                }
            }
        }
    }

    private List<String> getPlayerGroups(Player player) {
        return permissionAPI.getGroups(player);
    }


}
