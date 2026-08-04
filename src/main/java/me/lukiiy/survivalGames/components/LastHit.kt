package me.lukiiy.survivalGames.components

import me.lukiiy.flow.component.GameComponent
import java.util.UUID

class LastHit : GameComponent {
    var attacker: UUID? = null
    var expiresAt: Long = 0

    fun set(uuid: UUID) {
        attacker = uuid
        expiresAt = System.currentTimeMillis() + 10000L // 10s window
    }

    fun get(): UUID? {
        if (attacker != null && System.currentTimeMillis() > expiresAt) attacker = null

        return attacker
    }
}