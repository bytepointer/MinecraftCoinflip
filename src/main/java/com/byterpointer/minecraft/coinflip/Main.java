package com.byterpointer.minecraft.coinflip;

import com.byterpointer.minecraft.coinflip.commands.*;
import com.byterpointer.minecraft.coinflip.utils.EconomyManager;
import org.bukkit.plugin.java.JavaPlugin;

//COMMANDS


public final class Main extends JavaPlugin {

    EconomyManager economyManager = new EconomyManager();

    private void registerCommands() {

        getCommand("coinflip").setExecutor(new CoinflipCommand());
    }

    private boolean verifyDependences() {
        //temporarly

        if(getServer().getPluginManager().getPlugin("Vault") == null) return false;

        return true;
    }

    @Override
    public void onEnable() {
        // Plugin startup logic

        if(!verifyDependences()) {
            getLogger().severe("Error");
            return;
        }

        if(!economyManager.setupEconomy()) {
            getLogger().severe("Houve um erro ao iniciar.");
            return;
        }

        registerCommands();

        getLogger().info("Hello!");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
