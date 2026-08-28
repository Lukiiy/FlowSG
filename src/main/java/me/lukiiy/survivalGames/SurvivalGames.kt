package me.lukiiy.survivalGames

import me.lukiiy.flow.Flow
import me.lukiiy.survivalGames.map.ArenaAdapter
import org.bukkit.plugin.java.JavaPlugin

class SurvivalGames : JavaPlugin() {
    val worldAdapter: ArenaAdapter = ArenaAdapter()

    override fun onEnable() {
        Flow.getInstance().manager.register(Entry())
    }

    companion object {
        val instance: SurvivalGames
            get() = getPlugin(SurvivalGames::class.java)
    }
}
