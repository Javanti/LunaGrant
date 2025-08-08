package com.github.javanti.lunaGrant;

import com.github.javanti.lunaGrant.command.GrantAdminCMD;
import com.github.javanti.lunaGrant.command.GrantCMD;
import com.github.javanti.lunaGrant.config.LunaGrantConfig;
import com.github.javanti.lunaGrant.integration.PermissionAPI;
import com.github.javanti.lunaGrant.integration.impl.ConfigProtectionAPI;
import com.github.javanti.lunaGrant.integration.impl.LuckPermsAPi;
import com.github.javanti.lunaGrant.integration.impl.PermissionExAPI;
import com.github.javanti.lunaGrant.manager.PrivilegeManager;
import com.github.javanti.lunaGrant.util.Cooldown;
import com.github.javanti.lunaGrant.util.MySimpleLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class LunaGrant extends JavaPlugin {

    private final Cooldown cooldown = new Cooldown();
    private PrivilegeManager privilegeManager;

    @Override
    public void onEnable() {
        checkDependencyPlugins();
        PermissionAPI permissionAPI = checkPermissionPlugins();
        if(permissionAPI != null){
            LunaGrantConfig config = new LunaGrantConfig(this);
            privilegeManager = new PrivilegeManager(config,this,cooldown,permissionAPI);
            new GrantAdminCMD("grantAdmin",this,config);
            new GrantCMD("grant",this,config,privilegeManager);
        }

    }

    private void checkDependencyPlugins(){
        if(!new ConfigProtectionAPI().isEnabledAndExists()){
            MySimpleLogger.logError("не удалось найти плагин ConfigProtectionAPI. Проверьте наличие плагина и перезагрузите сервер.");
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if(privilegeManager != null){
            privilegeManager.saveData();
        }
    }

    private PermissionAPI checkPermissionPlugins(){
        PermissionExAPI permissionsExAPI = new PermissionExAPI();
        if(permissionsExAPI.isEnabledAndExists()){
            MySimpleLogger.logFine("обнаружен плагин PermissionEx.");
            return permissionsExAPI;
        }
        LuckPermsAPi luckPermsAPi = new LuckPermsAPi();
        if(luckPermsAPi.isEnabledAndExists()){
            MySimpleLogger.logFine("обнаружен плагин LuckPerms.");
            return luckPermsAPi;
        }
        MySimpleLogger.logError("не удалось найти ни permissionEx, ни LuckPerms плагин. Проверьте наличие плагина и перезагрузите сервер.");
        Bukkit.getPluginManager().disablePlugin(this);
        return null;
    }
}
