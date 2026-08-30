package me.lukiiy.survivalGames.components

import me.lukiiy.flow.FDefaults
import me.lukiiy.flow.FUtils.asMini
import me.lukiiy.flow.component.GameComponent
import net.kyori.adventure.text.Component

class Stats : GameComponent {
    private val startTime = System.currentTimeMillis()

    var surviveTime: Long = 0
        private set

    var ranking: Int = 0
        private set

    var kills: Int = 0

    fun finish(rank: Int) {
        if (ranking != 0) return

        ranking = rank
        surviveTime = System.currentTimeMillis() - startTime
    }

    fun getFormattedSurviveTime(): String {
        val seconds = surviveTime / 1000

        return String.format("%dm %02ds", seconds / 60, seconds % 60)
    }

    fun getFormatted(): Component = Component.empty().appendNewline().append("☞ You're ranked #$ranking, survived for ${getFormattedSurviveTime()} and killed $kills players!".asMini().color(FDefaults.GREEN)).appendNewline()
}