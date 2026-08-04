package me.lukiiy.survivalGames.map

import me.lukiiy.mapling.ManagedWorld
import me.lukiiy.mapling.WorldData
import me.lukiiy.mapling.provided.TomlWorldDataStore
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import java.io.File
import java.util.EnumSet

class ArenaData private constructor(val world: World, private val data: WorldData) {
    fun group(name: String): List<Location> = data.group(name).map { Location(world, it.x, it.y, it.z, it.yaw, it.pitch) }

    companion object {
        val VALID_CONTAINERS: Set<Material> = EnumSet.of(Material.CHEST, Material.BARREL, Material.TRAPPED_CHEST)

        fun load(name: String, source: File, world: World): ArenaData {
            val managed = ManagedWorld(name, source, world, WorldData()).apply {
                data = TomlWorldDataStore().load(dataFile)
            }

            return ArenaData(world, managed.data)
        }
    }
}

