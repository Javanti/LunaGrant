package com.github.javanti.lunaGrant.config;

import com.github.codelomer.configprotection.api.ConfigChecker;
import com.github.javanti.lunaGrant.util.ConfigFile;
import lombok.NonNull;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class PluginConfig {
    protected final ConfigFile configFile;
    protected final ConfigChecker configChecker;

    public PluginConfig(@NonNull JavaPlugin plugin, @NonNull String configPath) {
        configFile = new ConfigFile(plugin, configPath);
        configChecker = new ConfigChecker(plugin, configPath);
        configFile.saveDefaultConfig();
        loadConfig();
    }


    public abstract void loadConfig();

    public void reload(){
        configFile.reloadConfig();
        loadConfig();
    }

    protected ConfigurationSection getOrCreateSection(@NonNull ConfigurationSection section, @NonNull String path){
        ConfigurationSection result = section.getConfigurationSection(path);
        if(result == null){
            result = section.createSection(path);
        }
        return result;
    }
}
