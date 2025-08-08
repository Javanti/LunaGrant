package com.github.javanti.lunaGrant.integration.impl;

import com.github.javanti.lunaGrant.integration.IntegrationPlugin;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class ConfigProtectionAPI implements IntegrationPlugin {
    @Override
    public boolean isEnabledAndExists() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("ConfigProtectionAPI");
        return plugin != null && plugin.isEnabled();
    }
}
