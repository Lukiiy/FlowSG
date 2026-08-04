package me.lukiiy.survivalGames

import me.lukiiy.flow.GameEntry
import me.lukiiy.flow.setting.BooleanSetting
import me.lukiiy.flow.setting.CycleSetting
import me.lukiiy.flow.setting.Option
import me.lukiiy.survivalGames.map.ArenaAdapter
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor

class Entry : GameEntry("survivalgames", "Survival Games", ::Game, Component.text("Survival Games").color(TextColor.color(0xff854d))) {
    val map: CycleSetting<String> = setting(CycleSetting("map", "Map", "The background map", source = {
        val maps = SurvivalGames.getInstance().worldAdapter.listAvailableMaps().map { Option(it, ArenaAdapter.formatString(it)) }

        maps.ifEmpty { listOf(Option("none", "No maps available")) }
    }))

    val orderedSpawns: BooleanSetting = setting(BooleanSetting("orderedSpawns", "Ordered Spawns", "Spawns players around the ring in order instead of fully random", false))

    val soupItem: BooleanSetting = setting(BooleanSetting("soupItem", "Soup Loot", "Includes mushroom stew as instant-eat loot", true))
}