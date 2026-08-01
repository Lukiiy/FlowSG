package me.lukiiy.survivalGames;

import me.lukiiy.survivalGames.map.ArenaAdapter;
import org.bukkit.plugin.java.JavaPlugin;

public final class SurvivalGames extends JavaPlugin {
    public final ArenaAdapter worldAdapter = new ArenaAdapter();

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
