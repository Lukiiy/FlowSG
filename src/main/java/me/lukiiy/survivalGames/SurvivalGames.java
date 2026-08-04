package me.lukiiy.survivalGames;

import me.lukiiy.flow.Flow;
import me.lukiiy.survivalGames.map.ArenaAdapter;
import org.bukkit.plugin.java.JavaPlugin;

public final class SurvivalGames extends JavaPlugin {
    public final ArenaAdapter worldAdapter = new ArenaAdapter();

    @Override
    public void onEnable() {
        Flow.getInstance().getManager().register(new Entry());
    }

    public static SurvivalGames getInstance() {
        return JavaPlugin.getPlugin(SurvivalGames.class);
    }
}
