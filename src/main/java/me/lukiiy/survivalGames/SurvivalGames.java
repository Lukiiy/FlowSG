package me.lukiiy.survivalGames;

import org.bukkit.plugin.java.JavaPlugin;

public final class SurvivalGames extends JavaPlugin {
    @Override
    public void onEnable() {
        // Plugin startup logic
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static SurvivalGames getInstance() {
        return JavaPlugin.getPlugin(SurvivalGames.class);
    }
}
