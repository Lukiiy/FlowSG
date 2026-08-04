package me.lukiiy.survivalGames.components

import me.lukiiy.flow.component.GameComponent
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration

class Stats : GameComponent {
    private val startTime = System.currentTimeMillis()

    var surviveTime: Long = 0
        private set

    var ranking: Int = 0
        private set

    var kills: Int = 0
        private set

    fun addKill() = kills++

    fun finish(rank: Int) {
        if (ranking != 0) return

        ranking = rank
        surviveTime = System.currentTimeMillis() - startTime
    }

    fun getFormattedSurviveTime(): String {
        val seconds = surviveTime / 1000

        return String.format("%dm %02ds", seconds / 60, seconds % 60)
    }

    fun getFormatted(): Component = Component.empty()
        .appendNewline()
        .append(Component.text(" You Survived " + getFormattedSurviveTime()).color(NamedTextColor.YELLOW)).appendNewline()
        .append(Component.text(" Your Ranking Is ").color(NamedTextColor.YELLOW).append(Component.text("#$ranking").decorate(TextDecoration.BOLD))).appendNewline()
        .append(Component.text(" Kills: $kills").color(NamedTextColor.YELLOW))
        .appendNewline()
}