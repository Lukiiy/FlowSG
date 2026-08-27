package me.lukiiy.survivalGames

import me.lukiiy.flow.FUtils.asMini
import me.lukiiy.flow.GameEntry
import me.lukiiy.flow.setting.BooleanSetting
import me.lukiiy.flow.setting.CycleSetting
import me.lukiiy.flow.setting.DoubleSetting
import me.lukiiy.flow.setting.Option
import me.lukiiy.survivalGames.map.ArenaAdapter
import net.kyori.adventure.text.format.TextColor

class Entry : GameEntry("survivalgames", "Survival Games", ::Game, "Survival Games".asMini().color(TextColor.color(0xc4ff57))) {
    val map: CycleSetting<String> = setting(CycleSetting("map", "Map", "", source = {
        val maps = SurvivalGames.getInstance().worldAdapter.listAvailableMaps().map { Option(it, ArenaAdapter.formatString(it)) }

        maps.ifEmpty { listOf(Option("none", "No maps available")) }
    }))

    val orderedSpawns: BooleanSetting = setting(BooleanSetting("orderedSpawns", "Ordered Spawns", "Spawns players in order instead of fully random (Map dependent)", false))
    val soupItem: BooleanSetting = setting(BooleanSetting("soupItem", "Soup Loot", "Include instant-heal soup", true))
    val gracePeriod: DoubleSetting = setting(DoubleSetting("grace", "Grace Period", "No PVP countdown", 0.0, 30.0, 0.0, 1.0))
    val refillInterval: DoubleSetting = setting(DoubleSetting("refill", "Refill Delay (min)", "", 2.0, 5.0, 3.0, 1.0))
    val showdownInterval: DoubleSetting = setting(DoubleSetting("showdown", "Showdown Delay (min)", "", 2.0, 30.0, 15.0, 1.0))
}