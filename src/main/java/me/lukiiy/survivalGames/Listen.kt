package me.lukiiy.survivalGames

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import me.lukiiy.flow.FDefaults
import me.lukiiy.flow.FUtils.asMini
import me.lukiiy.flow.FlowPlayer
import me.lukiiy.flow.component.BasePlayer
import me.lukiiy.survivalGames.components.LastHit
import me.lukiiy.survivalGames.components.Stats
import me.lukiiy.survivalGames.map.Loot
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.TNTPrimed
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.*
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.event.player.PlayerMoveEvent

class Listen(private val game: Game) : Listener {
    @EventHandler
    fun move(e: PlayerMoveEvent) {
        if (!game.freeze.get()) return

        val from = e.from
        val to = e.to

        if (from.x != to.x || from.y != to.y || from.z != to.z) {
            e.isCancelled = true

            e.to = from.clone().apply {
                yaw = to.yaw
                pitch = to.pitch
            }
        }
    }

    @EventHandler
    fun damageByEntity(e: EntityDamageByEntityEvent) {
        val victim = e.entity as? Player ?: return
        val damager = resolveDamager(e.damager) ?: return
        val victimFlow = flowPlayer(victim) ?: return

        if (victimFlow.state != BasePlayer.State.PLAYING) return

        if (damager is Player) {
            flowPlayer(victim)?.let {
                val existing = it.get(LastHit::class.java)

                if (existing == null) it.attach(LastHit(damager.uniqueId)) else existing.update(damager.uniqueId)
            }

            if (game.grace.get()) {
                e.isCancelled = true

                damager.sendActionBar("PvP is disabled during the grace period!".asMini().color(FDefaults.RED))
                return
            }
        }
    }

    @EventHandler
    fun death(e: PlayerDeathEvent) {
        val fp = flowPlayer(e.player) ?: return

        fp.get(LastHit::class.java)?.get()?.let { Bukkit.getPlayer(it) }?.let {
            flowPlayer(it)?.get(Stats::class.java)?.kills++
        }

        e.player.apply {
            world.strikeLightningEffect(location)
        }

        game.eliminate(fp)
    }

    @EventHandler
    fun respawn(e: PlayerPostRespawnEvent) {
        if (flowPlayer(e.player) == null) return

        e.player.apply {
            teleportAsync(lastDeathLocation ?: game.arena.world.spawnLocation).thenAccept { gameMode = GameMode.SPECTATOR }
            sendMessage("You are now spectating!".asMini().color(FDefaults.RED))
        }
    }

    @EventHandler
    fun damage(e: EntityDamageEvent) {
        if (e.entity !is Player) return

        if (game.freeze.get()) e.isCancelled = true
    }

    @EventHandler
    fun blockBreak(e: BlockBreakEvent) {
        if (flowPlayer(e.player) == null || e.player.gameMode == GameMode.CREATIVE) return
        val b = e.getBlock()

        if (!b.blockData.requiresCorrectToolForDrops() && b.type.hardness < Material.OAK_LEAVES.hardness) return // can break very very easy2break blocks

        e.isCancelled = true
    }

    @EventHandler
    fun blockPlace(e: BlockPlaceEvent) {
        val b = e.getBlock()
        val replacedState = e.blockReplacedState

        if (e.blockPlaced.type == Material.TNT) {
            Bukkit.getRegionScheduler().run(SurvivalGames.instance, b.location) { `_`: ScheduledTask? ->
                b.world.spawn(b.location.toCenterLocation().add(0.0, -.5, 0.0), TNTPrimed::class.java) {
                    it.fuseTicks = 80
                    it.source = e.getPlayer()
                }

                b.world.playSound(b.location, Sound.ENTITY_TNT_PRIMED, 1f, 1f)

                b.type = replacedState.type
                b.blockData = replacedState.blockData
            }
        }
    }

    @EventHandler
    fun expBottle(e: ExpBottleEvent) {
        val shooter = e.entity.shooter as? Player ?: return
        if (flowPlayer(shooter) == null) return

        e.experience *= 3
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun consume(e: PlayerItemConsumeEvent) {
        if (e.item.isSimilar(Loot.SOUP)) e.getPlayer().heal(7.0, EntityRegainHealthEvent.RegainReason.CUSTOM)
    }

    @EventHandler
    fun openInv(e: InventoryOpenEvent) {
        if (game.freeze.get()) e.isCancelled = true
    }

    @EventHandler
    fun noExplosionGrief(e: EntityExplodeEvent) {
        e.blockList().clear()
    }

    @EventHandler
    fun noExplosionGrief2(e: BlockExplodeEvent) {
        e.blockList().clear()
    }

    private fun resolveDamager(entity: Entity): Entity? = when (entity) {
        is Player -> entity
        is Projectile -> entity.shooter as? Entity
        else -> null
    }

    private fun flowPlayer(player: Player): FlowPlayer? = game.getPlayers().filterIsInstance<FlowPlayer>().firstOrNull { it.player == player }
}
