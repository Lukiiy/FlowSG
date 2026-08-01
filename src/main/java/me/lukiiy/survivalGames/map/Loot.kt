package me.lukiiy.survivalGames.map

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.Consumable
import io.papermc.paper.datacomponent.item.FoodProperties
import me.lukiiy.survivalGames.SurvivalGames
import org.bukkit.Material
import org.bukkit.NamespacedKey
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

    private fun mat(vararg items: Material) = items[rng.nextInt(items.size)]

    fun chest(includeSoup: Boolean): List<ItemStack> {
        val loot = mutableListOf<ItemStack>()

        if (rng.nextInt(3) == 0) loot.add(ItemStack.of(mat(Material.WOODEN_SWORD, Material.STONE_SWORD, Material.GOLDEN_SWORD)))
        if (rng.nextInt(4) == 0) loot.add(ItemStack.of(mat(Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.CHAINMAIL_HELMET, Material.GOLDEN_HELMET)))
        if (rng.nextBoolean()) loot.add(ItemStack.of(mat(Material.BREAD, Material.APPLE, Material.CARROT, Material.COOKED_PORKCHOP), 1 + rng.nextInt(4)))
        if (rng.nextInt(3) == 0) loot.add(ItemStack.of(Material.ARROW, 3 + rng.nextInt(6)))
        if (rng.nextInt(5) == 0) loot.add(ItemStack.of(Material.BOW))
        if (rng.nextInt(4) == 0) loot.add(ItemStack.of(Material.STRING, 1 + rng.nextInt(3)))
        if (rng.nextInt(4) == 0) loot.add(ItemStack.of(Material.STICK, 1 + rng.nextInt(2)))
        if (rng.nextInt(6) == 0) loot.add(ItemStack.of(Material.FLINT))
        if (rng.nextInt(8) == 0) loot.add(ItemStack.of(Material.IRON_INGOT, 1 + rng.nextInt(2)))
        if (rng.nextInt(10) == 0) loot.add(ItemStack.of(Material.GOLDEN_APPLE))
        if (includeSoup && rng.nextInt(6) == 0) loot.add(SOUP)
        if (rng.nextInt(5) == 0) loot.add(ItemStack.of(Material.EGG, 1 + rng.nextInt(3)))

        if (loot.isEmpty()) loot.add(ItemStack.of(Material.STICK))

        return loot
    }

    fun center(includeSoup: Boolean): List<ItemStack> {
        val loot = mutableListOf<ItemStack>()

        loot.add(ItemStack.of(mat(Material.IRON_SWORD, Material.DIAMOND_SWORD)))
        loot.add(ItemStack.of(mat(Material.IRON_HELMET, Material.DIAMOND_HELMET)))
        loot.add(ItemStack.of(mat(Material.IRON_CHESTPLATE, Material.DIAMOND_CHESTPLATE)))
        loot.add(ItemStack.of(mat(Material.IRON_LEGGINGS, Material.DIAMOND_LEGGINGS)))
        loot.add(ItemStack.of(mat(Material.IRON_BOOTS, Material.DIAMOND_BOOTS)))
        loot.add(ItemStack.of(Material.BOW))
        loot.add(ItemStack.of(Material.ARROW, 8 + rng.nextInt(8)))
        loot.add(ItemStack.of(Material.GOLDEN_APPLE, 1 + rng.nextInt(2)))
        if (rng.nextBoolean()) loot.add(ItemStack.of(Material.ENCHANTED_GOLDEN_APPLE))
        loot.add(ItemStack.of(Material.COOKED_BEEF, 3 + rng.nextInt(5)))
        if (rng.nextBoolean()) loot.add(ItemStack.of(Material.FLINT_AND_STEEL))
        if (rng.nextInt(3) == 0) loot.add(ItemStack.of(Material.ENDER_PEARL, 1 + rng.nextInt(2)))
        if (rng.nextBoolean()) loot.add(ItemStack.of(Material.EXPERIENCE_BOTTLE, 2 + rng.nextInt(5)))
        if (includeSoup) loot.add(SOUP)

        return loot
    }
}