package com.github.javanti.lunaGrant.config;

import com.github.codelomer.configprotection.model.params.impl.ConfigNumberParams;
import com.github.codelomer.configprotection.model.params.impl.ConfigStringParams;
import com.github.javanti.lunaGrant.module.GroupSettings;
import com.github.javanti.lunaGrant.util.SimpleUtil;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import lombok.Getter;
import lombok.NonNull;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
@Getter
public class LunaGrantConfig extends PluginConfig {
    private final static String CONFIG_PATH = "config.yml";
    private Map<String, GroupSettings> groupSettings;
    private Multimap<String, GroupSettings> groupSettingsFromParentGroup;

    public LunaGrantConfig(@NonNull JavaPlugin plugin){
        super(plugin, CONFIG_PATH);
    }


    public void loadConfig(){
        groupSettings = new HashMap<>();
        groupSettingsFromParentGroup = HashMultimap.create();
        ConfigurationSection section = configFile.getConfig();


        ConfigurationSection privilegesSection = getOrCreateSection(section, "privileges");

        for(String groupParentName : privilegesSection.getKeys(false)){

            ConfigurationSection privilegeParentNameSection = getOrCreateSection(privilegesSection, groupParentName);

            for(String groupName : privilegeParentNameSection.getKeys(false)){
                String displayName = configChecker.checkString(new ConfigStringParams(privilegeParentNameSection, groupName+".display-name").setDef("null").canBeEmpty(false));
                int count = configChecker.checkInt(new ConfigNumberParams<Integer>(privilegeParentNameSection,groupName+".count").setMinLimit(1).setDef(1));

                String commandFormat = configChecker.checkString(new ConfigStringParams(privilegeParentNameSection, groupName+".command")
                        .canBeEmpty(false).setDef("lp user {PLAYER} parent add king"));

                String cooldownFormat = configChecker.checkString(new ConfigStringParams(privilegeParentNameSection, groupName+".cooldown")
                        .canBeEmpty(false).setDef("1m").filter(SimpleUtil::isValidCooldownFormat,"не правильный формат времени"));
                String broadcastMessage = configChecker.checkString(new ConfigStringParams(privilegeParentNameSection, groupName+".broadcast").canBeEmpty(true).setDef(""));

                GroupSettings privilegeSettings = new GroupSettings(groupParentName.toLowerCase(Locale.ENGLISH),
                        groupName.toLowerCase(Locale.ENGLISH), commandFormat,broadcastMessage, count, SimpleUtil.parseCooldown(cooldownFormat),displayName);

                this.groupSettings.put(privilegeSettings.getFullName(), privilegeSettings);
                this.groupSettingsFromParentGroup.put(privilegeSettings.parentGroupName(),privilegeSettings);
            }
        }
    }

    public List<String> getText(@NonNull String path){
        ConfigurationSection messageSection = getOrCreateSection(configFile.getConfig(),"messages");
        return messageSection.getStringList(path);
    }

    public String getText(@NonNull String path, @NonNull String def){
        ConfigurationSection messageSection = getOrCreateSection(configFile.getConfig(),"messages");
        return messageSection.getString(path,def);
    }

    public GroupSettings getGroupSettings(@NonNull String groupParentName, @NonNull String groupName) {
        return groupSettings.get(groupParentName.toLowerCase(Locale.ENGLISH)+"."+groupName.toLowerCase(Locale.ENGLISH));
    }

    public Set<GroupSettings> getGroupSettings(String groupParentName) {
        return new HashSet<>(groupSettingsFromParentGroup.get(groupParentName.toLowerCase(Locale.ENGLISH)));
    }
}
