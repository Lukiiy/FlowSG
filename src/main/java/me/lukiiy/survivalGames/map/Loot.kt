package me.lukiiy.survivalGames.map

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.Consumable
import io.papermc.paper.datacomponent.item.FoodProperties
import me.lukiiy.survivalGames.SurvivalGames
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import java.util.concurrent.ThreadLocalRandom

object Loot {
    private val rng = ThreadLocalRandom.current()
    val KEY: NamespacedKey = NamespacedKey(SurvivalGames.getInstance(), "item")

    val SOUP: ItemStack = ItemStack.of(Material.MUSHROOM_STEW).apply {
        setData(DataComponentTypes.CONSUMABLE, Consumable.consumable().hasConsumeParticles(true).consumeSeconds(.001f).build())
        setData(DataComponentTypes.FOOD, FoodProperties.food().canAlwaysEat(true).nutrition(1).saturation(0f).build())
        editPersistentDataContainer { it.set(KEY, PersistentDataType.BOOLEAN, true) }
    }

    data class Entry(val item: ItemStack, val weight: Int, val range: IntRange = IntRange(1, 1)) {
        fun roll(): ItemStack {
            val count = if (range.first == range.last) range.first else rng.nextInt(range.first, range.last + 1)

            return item.clone().apply { amount = count }
        }
    }

    val NORMAL = listOf(
        Entry(ItemStack.of(Material.STICK), 14),
        Entry(ItemStack.of(Material.BREAD), 12, 1..3),
        Entry(ItemStack.of(Material.APPLE), 12, 1..2),
        Entry(ItemStack.of(Material.CARROT), 10, 1..1),
        Entry(ItemStack.of(Material.WOODEN_SWORD), 9),
        Entry(ItemStack.of(Material.STONE_SWORD), 8),
        Entry(ItemStack.of(Material.STONE_AXE), 7),
        Entry(ItemStack.of(Material.LEATHER_HELMET), 9),
        Entry(ItemStack.of(Material.LEATHER_CHESTPLATE), 9),
        Entry(ItemStack.of(Material.LEATHER_LEGGINGS), 8),
        Entry(ItemStack.of(Material.LEATHER_BOOTS), 8),
        Entry(ItemStack.of(Material.CHAINMAIL_HELMET), 6),
        Entry(ItemStack.of(Material.CHAINMAIL_BOOTS), 6),
        Entry(ItemStack.of(Material.STRING), 9, 1..3),
        Entry(ItemStack.of(Material.FLINT), 7, 1..2),
        Entry(ItemStack.of(Material.FISHING_ROD), 5),
        Entry(ItemStack.of(Material.BOW), 5),
        Entry(ItemStack.of(Material.ARROW), 6, 2..5),
        Entry(ItemStack.of(Material.COMPASS), 4),
        Entry(ItemStack.of(Material.IRON_INGOT), 3, 1..2),
        Entry(ItemStack.of(Material.GOLDEN_HELMET), 3),
        Entry(ItemStack.of(Material.GOLDEN_APPLE), 2),
        Entry(ItemStack.of(Material.EGG),2, 1..3),
        Entry(SOUP.clone(), 5)
    )

    val MID = listOf(
        Entry(ItemStack.of(Material.IRON_SWORD), 10),
        Entry(ItemStack.of(Material.DIAMOND_SWORD), 6),
        Entry(ItemStack.of(Material.IRON_HELMET), 9),
        Entry(ItemStack.of(Material.IRON_CHESTPLATE), 9),
        Entry(ItemStack.of(Material.IRON_LEGGINGS), 9),
        Entry(ItemStack.of(Material.IRON_BOOTS), 9),
        Entry(ItemStack.of(Material.DIAMOND_HELMET), 5),
        Entry(ItemStack.of(Material.DIAMOND_CHESTPLATE), 5),
        Entry(ItemStack.of(Material.DIAMOND_LEGGINGS), 5),
        Entry(ItemStack.of(Material.DIAMOND_BOOTS), 5),
        Entry(ItemStack.of(Material.BOW), 8),
        Entry(ItemStack.of(Material.ARROW), 9, 4..10),
        Entry(ItemStack.of(Material.GOLDEN_APPLE), 9, 2..4),
        Entry(ItemStack.of(Material.ENCHANTED_GOLDEN_APPLE), 2),
        Entry(ItemStack.of(Material.COOKED_BEEF), 8, 2..4),
        Entry(ItemStack.of(Material.FLINT_AND_STEEL), 6),
        Entry(ItemStack.of(Material.TNT), 7, 2..5),
        Entry(ItemStack.of(Material.EXPERIENCE_BOTTLE), 4, 2..6),
        Entry(ItemStack.of(Material.DIAMOND), 4),
        Entry(ItemStack.of(Material.ANVIL), 3),
        Entry(ItemStack.of(Material.CRAFTING_TABLE), 3),
        Entry(SOUP.clone(), 7)
    )

    private fun pick(pool: List<Entry>): ItemStack {
        val total = pool.sumOf { it.weight }
        var roll = rng.nextInt(total)

        for (entry in pool) {
            if (roll < entry.weight) return entry.roll()

            roll -= entry.weight
        }

        return pool.last().roll()
    }

    private fun apply(inventory: Inventory, pool: List<Entry>, rolls: Int) {
        val items = mutableListOf<ItemStack>()

        repeat(rolls) { items.add(pick(pool)) }

        val slots = (0 until inventory.size).shuffled().iterator()

        for (item in items) {
            if (!slots.hasNext()) break

            inventory.setItem(slots.next(), item)
        }
    }

    fun List<Entry>.getRandomLoot(): ItemStack? {
        val totalWeight = this.sumOf { it.weight }
        if (totalWeight <= 0) return null

        var value = rng.nextInt(totalWeight)

        for (entry in this) {
            if (value < entry.weight) return entry.roll()

            value -= entry.weight
        }

        return null
    }

    fun fillChest(inventory: Inventory) = apply(inventory, NORMAL, 3 + rng.nextInt(3))

    fun fillCenter(inventory: Inventory) = apply(inventory, MID, 5 + rng.nextInt(3))
}