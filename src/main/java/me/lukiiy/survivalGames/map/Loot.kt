package me.lukiiy.survivalGames.map

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.Consumable
import io.papermc.paper.datacomponent.item.FoodProperties
import io.papermc.paper.datacomponent.item.PotionContents
import io.papermc.paper.util.Tick
import me.lukiiy.survivalGames.SurvivalGames
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import java.time.Duration
import java.util.concurrent.ThreadLocalRandom

object Loot {
    val KEY: NamespacedKey = NamespacedKey(SurvivalGames.instance, "item")

    val SOUP: ItemStack by lazy {
        ItemStack.of(Material.MUSHROOM_STEW).apply {
            setData(DataComponentTypes.CONSUMABLE, Consumable.consumable().hasConsumeParticles(true).consumeSeconds(.05f).build())
            setData(DataComponentTypes.FOOD, FoodProperties.food().canAlwaysEat(true).nutrition(4).saturation(1f).build())
            editPersistentDataContainer { it.set(KEY, PersistentDataType.BOOLEAN, true) }
        }
    }

    fun customPot(material: Material, effectType: PotionEffectType, duration: Duration, amplifier: Int): ItemStack {
        val item = ItemStack.of(material)
        val value = effectType.key.value().replace("speed", "swiftness").replace("instant_damage", "harming")
        val contents = PotionContents.potionContents().customName(value).customColor(effectType.color).addCustomEffect(PotionEffect(effectType, Tick.tick().fromDuration(duration), amplifier, false, true, true)).build()

        item.setData(DataComponentTypes.POTION_CONTENTS, contents)

        return item
    }

    data class Entry(val item: ItemStack, val weight: Int, val range: IntRange = 1..1) {
        fun roll(): ItemStack {
            val count = if (range.first == range.last) range.first else ThreadLocalRandom.current().nextInt(range.first, range.last + 1)

            return item.clone().apply { amount = count }
        }
    }

    val NORMAL: List<Entry> = listOf(
        // craft
        Entry(ItemStack.of(Material.STICK), 16, 1..2),
        Entry(ItemStack.of(Material.STRING), 12, 1..3),
        Entry(ItemStack.of(Material.FLINT), 10, 1..2),
        Entry(ItemStack.of(Material.FEATHER), 10, 1..3),
        Entry(ItemStack.of(Material.IRON_INGOT), 4, 1..1), // rare
        Entry(ItemStack.of(Material.GOLD_INGOT), 5, 1..2),

        // weapons
        Entry(ItemStack.of(Material.WOODEN_SWORD), 10),
        Entry(ItemStack.of(Material.WOODEN_AXE), 12),
        Entry(ItemStack.of(Material.STONE_AXE), 7),
        Entry(ItemStack.of(Material.STONE_SWORD), 3), // MCSG rare T1 drop

        // blitzz
        Entry(ItemStack.of(Material.FISHING_ROD), 8),
        Entry(ItemStack.of(Material.SNOWBALL), 10, 4..8),
        Entry(ItemStack.of(Material.EGG), 10, 4..8),
        Entry(ItemStack.of(Material.BOW), 6),
        Entry(ItemStack.of(Material.ARROW), 8, 3..7),

        // custom
        Entry(SOUP, 9),

        // armor
        Entry(ItemStack.of(Material.LEATHER_HELMET), 9),
        Entry(ItemStack.of(Material.LEATHER_CHESTPLATE), 8),
        Entry(ItemStack.of(Material.LEATHER_LEGGINGS), 8),
        Entry(ItemStack.of(Material.LEATHER_BOOTS), 9),
        Entry(ItemStack.of(Material.GOLDEN_HELMET), 6),
        Entry(ItemStack.of(Material.GOLDEN_BOOTS), 6),
        Entry(ItemStack.of(Material.CHAINMAIL_HELMET), 4),
        Entry(ItemStack.of(Material.CHAINMAIL_BOOTS), 4),

        // food
        Entry(ItemStack.of(Material.PORKCHOP), 12, 1..3),
        Entry(ItemStack.of(Material.BEEF), 12, 1..3),
        Entry(ItemStack.of(Material.APPLE), 10, 1..2),
        Entry(ItemStack.of(Material.BREAD), 10, 1..2),
        Entry(ItemStack.of(Material.GOLDEN_APPLE), 2),

        // misc
        Entry(ItemStack.of(Material.COMPASS), 4),
        Entry(ItemStack.of(Material.COBWEB), 5, 1..2)
    )

    val MID: List<Entry> = listOf(
        // weapons
        Entry(ItemStack.of(Material.STONE_SWORD), 12),
        Entry(ItemStack.of(Material.IRON_SWORD), 7),
        Entry(ItemStack.of(Material.DIAMOND_SWORD), 1), // Very rare direct drop
        Entry(ItemStack.of(Material.BOW), 9),
        Entry(ItemStack.of(Material.ARROW), 10, 6..12),

        // armor
        Entry(ItemStack.of(Material.CHAINMAIL_CHESTPLATE), 9),
        Entry(ItemStack.of(Material.CHAINMAIL_LEGGINGS), 9),
        Entry(ItemStack.of(Material.IRON_HELMET), 7),
        Entry(ItemStack.of(Material.IRON_BOOTS), 7),
        Entry(ItemStack.of(Material.IRON_CHESTPLATE), 4),
        Entry(ItemStack.of(Material.IRON_LEGGINGS), 4),
        Entry(ItemStack.of(Material.DIAMOND_HELMET), 2),
        Entry(ItemStack.of(Material.DIAMOND_BOOTS), 2),

        // craft
        Entry(ItemStack.of(Material.DIAMOND), 5, 1..1),
        Entry(ItemStack.of(Material.IRON_INGOT), 8, 1..3),

        // custom
        Entry(SOUP, 12),

        // from... Blitz?
        Entry(ItemStack.of(Material.GOLDEN_APPLE), 8, 1..2),
        Entry(ItemStack.of(Material.FLINT_AND_STEEL), 6),
        Entry(ItemStack.of(Material.TNT), 6, 2..4),
        Entry(ItemStack.of(Material.EXPERIENCE_BOTTLE), 7, 3..8),
        Entry(ItemStack.of(Material.COOKED_BEEF), 10, 2..4),
        Entry(customPot(Material.SPLASH_POTION, PotionEffectType.SPEED, Duration.ofSeconds(15), 1), 5),
        Entry(customPot(Material.SPLASH_POTION, PotionEffectType.SLOWNESS, Duration.ofSeconds(8), 0), 4)
    )

    private fun List<Entry>.rollRandom(): ItemStack? {
        val totalWeight = sumOf { it.weight }
        if (totalWeight <= 0) return null

        var value = ThreadLocalRandom.current().nextInt(totalWeight)

        for (entry in this) {
            if (value < entry.weight) return entry.roll()

            value -= entry.weight
        }

        return lastOrNull()?.roll()
    }

    private fun apply(inventory: Inventory, pool: List<Entry>, rolls: Int) {
        inventory.clear()

        val items = mutableListOf<ItemStack>()

        repeat(rolls) {
            pool.rollRandom()?.let { items.add(it) }
        }

        val slots = (0 until inventory.size).shuffled(ThreadLocalRandom.current()).iterator()
        for (item in items) {
            if (!slots.hasNext()) break

            inventory.setItem(slots.next(), item)
        }
    }

    fun fillChest(inventory: Inventory) = apply(inventory, NORMAL, 3 + ThreadLocalRandom.current().nextInt(3))

    fun fillCenter(inventory: Inventory) = apply(inventory, MID, 4 + ThreadLocalRandom.current().nextInt(3))
}