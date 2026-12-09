package me.lukiiy.survivalGames

import me.lukiiy.flow.*
import me.lukiiy.flow.FUtils.asMini
import me.lukiiy.flow.FUtils.softReset
import me.lukiiy.flow.component.BasePlayer
import me.lukiiy.flow.setting.GameSetup
import me.lukiiy.survivalGames.components.LastHit
import me.lukiiy.survivalGames.components.Stats
import me.lukiiy.survivalGames.map.ArenaAdapter
import me.lukiiy.survivalGames.map.ArenaData
import me.lukiiy.survivalGames.map.Loot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.*
import org.bukkit.block.Container
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import java.io.File
import java.time.Duration
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.stream.Collectors

class Game : Minigame() {
    lateinit var arena: ArenaData

    private var elapsed = 0
    private var tickCount = 0
    private var nextRefill = 0

    val freeze = AtomicBoolean(false)
    val grace = AtomicBoolean(false)
    val end = AtomicBoolean(false)

    @Volatile var showdown = false

    private var graceCountdown: Countdown? = null
    private var showdownCountdown: Countdown? = null

    var showdownDelay = 0
    var refillDelay = 0

    val normalChests = HashSet<Location>()
    val centerChests = HashSet<Location>()
    val boards = mutableMapOf<UUID, Board>()

    private val timerSystem = GameHandler { _ ->
        if (++tickCount % 20 != 0) return@GameHandler

        elapsed++

        val remaining = if (showdown) 0 else showdownDelay - elapsed

        val event: String
        val eventRemaining: Int

        if (remaining <= 60) {
            event = "Showdown"
            eventRemaining = remaining.coerceAtLeast(0)
        } else {
            event = "Refill"
            eventRemaining = (nextRefill - elapsed).coerceAtLeast(0)
        }

        val eventtimeComponent = Component.empty().append("⏳ $event: ".asMini().color(FDefaults.DARK_BLUE)).append("%d:%02d".format(eventRemaining / 60, eventRemaining % 60).asMini())

        boards.values.forEach { b -> b.update(eventtimeComponent) }

        if (!showdown && elapsed >= nextRefill && nextRefill < showdownDelay) {
            broadcast("⚗ Chests have been refilled!".asMini().color(FDefaults.YELLOW))
            fillChests()
            nextRefill += refillDelay
        }

        when (showdownDelay - elapsed) {
            60 -> broadcast("\uD83D\uDD14 Showdown begins in 1 minute!".asMini().color(FDefaults.ORANGE))
            30 -> broadcast("\uD83D\uDD14 Showdown begins in 30 seconds!".asMini().color(FDefaults.ORANGE))
            in 1..10 -> broadcast("\uD83D\uDD14 Showdown begins in ${showdownDelay - elapsed}!".asMini().color(FDefaults.ORANGE))
            0 -> {
                broadcast("\uD83D\uDD14 Showdown! You've got 10 seconds to prepare!".asMini().color(FDefaults.ORANGE))
                startDeathmatch()
            }
        }
    }


    override fun listeners(): List<Listener> = listOf(Listen(this))

    override fun setup(): GameSetup {
        val mapErr = MinigameException("No arena is selected or registered.")

        return GameSetup({
            val map = entry().map.value
            val source = File(ArenaAdapter.MAPS_DIR, map).takeIf { it.isDirectory } ?: throw mapErr
            val world = SurvivalGames.instance.worldAdapter.load(source) ?: throw mapErr

            arena = ArenaData.load(map, source, world).apply {
                world.setGameRule(GameRules.LOCATOR_BAR, false)
                world.setGameRule(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0)
                world.setGameRule(GameRules.RANDOM_TICK_SPEED, 0)
                world.setGameRule(GameRules.BLOCK_DROPS, false)

                world.difficulty = Difficulty.HARD
            }

            val spawns = arena.group("spawn")
            if (spawns.isEmpty()) throw MinigameException("Arena has no spawn points.")

            showdownDelay = entry().showdownInterval.value.toInt() * 60
            refillDelay = entry().refillInterval.value.toInt() * 60
            nextRefill = refillDelay

            arena.group("chest").forEach { loc ->
                val b = loc.block
                if (ArenaData.VALID_CONTAINERS.contains(b.type) && b.state is Container) normalChests.add(b.location)
            }

            arena.group("midchest").forEach { loc ->
                val b = loc.block
                if (ArenaData.VALID_CONTAINERS.contains(b.type) && b.state is Container) centerChests.add(b.location)
            }

            fillChests()

            CompletableFuture.completedFuture(null)
        })
    }

    override fun onStart() {
        val graceEntry = entry().gracePeriod.value

        if (graceEntry > 0) {
            grace.set(true)

            graceCountdown = Countdown(SurvivalGames.instance, Duration.ofSeconds(graceEntry.toLong()), { c: Long ->
                if (c < 6) forEachPlayer { fp ->
                    fp.player.apply {
                        playSound(this, Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.MASTER, 1f, 1f)
                        sendMessage("\uD83D\uDDE1 Grace period ends in $c seconds!".asMini().color(FDefaults.RED)) // todo oooooooo
                    }
                }
            }, {
                grace.set(false)

                broadcast("\uD83D\uDDE1 The grace period is over!".asMini().color(FDefaults.RED))
            })
        }

        val world = arena.world.apply {
            worldBorder.center = spawnLocation
        }

        val fallback = world.spawnLocation

        val spawns: MutableList<Location?> = arena.group("spawn").stream().map { loc ->
            val location = loc.clone()
            val dir = fallback.toVector().subtract(location.toVector())

            dir.setY(0)
            if (dir.lengthSquared() > 0) location.setDirection(dir)

            location
        }.collect(Collectors.toList())

        val random = ThreadLocalRandom.current()

        if (entry().orderedSpawns.value) {
            Collections.rotate(spawns, random.nextInt(spawns.size))
        } else {
            spawns.shuffle(random)
        }

        val spawnIndex = AtomicInteger(0)

        forEachPlayer {
            val stats = Stats()

            it.attach(stats)

            val spawn = if (spawns.isEmpty()) fallback else spawns[spawnIndex.getAndIncrement() % spawns.size]!!.clone().add(0.0, -.5, 0.0)

            it.player.apply {
                teleportAsync(spawn).thenAccept { _ -> softReset(GameMode.ADVENTURE) }
                setRespawnLocation(fallback, true)

                boards[uniqueId] = Board(this, stats)
            }
        }

        freeze.set(true)

        Countdown(SurvivalGames.instance, Duration.ofSeconds(5), { c ->
            val secondsLeft = (c + 1).toInt()

            val color = when {
                secondsLeft > 3 -> FDefaults.GREEN
                secondsLeft == 2 -> FDefaults.ORANGE
                secondsLeft == 1 -> FDefaults.RED
                else -> FDefaults.YELLOW
            }

            // Action bar countdown :3
            val active = "▌".repeat(secondsLeft)
            val inactive = "▌".repeat((5 - secondsLeft))

            forEachPlayer {
                it!!.player.apply {
                    sendActionBar("Game Start ".asMini().append("»".asMini().decorate(TextDecoration.BOLD)).appendSpace().append(active.asMini().color(color)).append(inactive.asMini().color(FDefaults.DARK_GRAY)).append(" $secondsLeft".asMini()))
                    playSound(this, Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.MASTER, 1f, 1f + ((5 - secondsLeft) * .15f))
                }
            }
        }, {
            freeze.set(false)
            graceCountdown?.start()
            addSystem(timerSystem)

            forEachPlayer {
                it!!.player.apply {
                    sendActionBar(Component.empty())
                    playSound(this, Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.MASTER, 1f, 2f)

                    gameMode = GameMode.SURVIVAL
                }
            }
        }).start()
    }

    override fun onStop() {
        boards.values.forEach { it.destroy() }
        boards.clear()

        Flow.getInstance().manager.lobby?.let { forEachPlayer(it::sendToLobby) }
        arena.let { SurvivalGames.instance.worldAdapter.unload(it.world) }

        normalChests.clear()
        centerChests.clear()
    }

    private fun startDeathmatch() {
        if (showdown) return
        showdown = true

        val alive = getAlive()
        if (alive.isEmpty()) return

        val world = arena.world
        val spawn = world.spawnLocation.clone()

        for (x in -8..8) {
            for (y in -8..8) {
                for (z in -8..8) {
                    val block = world.getBlockAt(spawn.blockX + x, spawn.blockY + y, spawn.blockZ + z)

                    if (block.type in ArenaData.VALID_CONTAINERS) block.type = Material.AIR
                }
            }
        }

        graceCountdown?.stop()
        grace.set(true)

        showdownCountdown = Countdown(SurvivalGames.instance, Duration.ofSeconds(10), { c ->
            if (c < 6) {
                forEachPlayer {
                    it.player.apply {
                        sendMessage("\uD83D\uDDE1 Invulnerability ends in $c seconds!".asMini().color(FDefaults.RED))
                        playSound(this, Sound.ENTITY_ARROW_HIT_PLAYER, SoundCategory.MASTER, 1f, 1f)
                    }
                }
            }
        }, { grace.set(false) })

        showdownCountdown!!.start()
        alive.forEach { it.player.teleport(spawn) }
        world.worldBorder.size = 50.0
    }

    // Elimination

    fun getAlive(): List<FlowPlayer> = getPlayers().filterIsInstance<FlowPlayer>().filter { it.state == BasePlayer.State.PLAYING }

    fun eliminate(fp: FlowPlayer) {
        if (fp.state != BasePlayer.State.PLAYING) return

        fp.apply {
            get(Stats::class.java)?.finish(getAlive().size)
            state = BasePlayer.State.SPECTATING
            detach(LastHit::class.java)
        }

        fp.player.apply {
            scheduler.runDelayed(SurvivalGames.instance, {
                spigot().respawn()

                gameMode = GameMode.SPECTATOR
            }, null, 5L)
        }

        getAlive().let {
            if (it.size < 2) end (it.firstOrNull())
        }
    }

    fun end(winner: FlowPlayer?) {
        if (!end.compareAndSet(false, true)) return

        graceCountdown?.stop()
        showdownCountdown?.stop()
        removeSystem(timerSystem)

        winner?.get(Stats::class.java)?.finish(1)

        Bukkit.getGlobalRegionScheduler().run(SurvivalGames.instance) {
            broadcast(Component.text(if (winner != null) "${winner.player.name} has won!" else "No one won!").color(NamedTextColor.GOLD))

            winner?.player?.sendMessage(winner.get(Stats::class.java)?.getFormatted() ?: Component.empty())
        }

        Bukkit.getGlobalRegionScheduler().runDelayed(SurvivalGames.instance, { stop() }, 100L)
    }

    // help?

    private fun fillChests() {
        normalChests.forEach { loc -> (loc.block.state as? Container)?.let { Loot.fillChest(it.inventory) } }
        centerChests.forEach { loc -> (loc.block.state as? Container)?.let { Loot.fillCenter(it.inventory) } }
    }

    class Board(player: Player, val stats: Stats?) {
        private val board = OnlyBoard(player, "Last Stand".asMini().color(FDefaults.YELLOW).decorate(TextDecoration.BOLD))

        fun update(timerLine: Component) {
            val kills = (stats?.kills ?: 0).toString()

            board.updateLines(
                timerLine,
                Component.empty().append("\uD83D\uDDE1 Kills: ".asMini().color(FDefaults.DARK_BLUE)).append(kills.asMini())
            )
        }

        fun destroy() = board.destroy()
    }

    fun entry(): Entry = entry as Entry
}