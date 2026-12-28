package de.jarox.paplin.test

import de.jarox.paplin.chat.component
import de.jarox.paplin.data.dataKey
import de.jarox.paplin.data.get
import de.jarox.paplin.item.edit
import de.jarox.paplin.item.item
import io.papermc.paper.datacomponent.DataComponentTypes
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Suppress("UnstableApiUsage")
fun ServerTests.itemTests() {
    test("item: the builder sets every part") {
        val kind = plugin.dataKey<String>("kind")
        val sword =
            item(Material.DIAMOND_SWORD) {
                name("Excalibur") { color = NamedTextColor.GOLD }
                lore("Pulled from a stone")
                lore(component("Twice") { italic = true })
                enchant(Enchantment.SHARPNESS, 10)
                unbreakable = true
                glowing = false
                maxStackSize = 5
                hide(DataComponentTypes.ATTRIBUTE_MODIFIERS)
                hide(DataComponentTypes.UNBREAKABLE)
                data(kind, "legendary")
            }

        val expectedName =
            component("Excalibur") {
                color = NamedTextColor.GOLD
                italic = false
            }
        assertEquals(expectedName, sword.getData(DataComponentTypes.CUSTOM_NAME))
        assertEquals(
            listOf(component("Pulled from a stone") { italic = false }, component("Twice") { italic = true }),
            sword.lore(),
        )
        assertEquals(10, sword.getEnchantmentLevel(Enchantment.SHARPNESS))
        assertTrue(sword.hasData(DataComponentTypes.UNBREAKABLE))
        assertEquals(5, sword.maxStackSize)
        assertEquals(2, sword.getData(DataComponentTypes.TOOLTIP_DISPLAY)?.hiddenComponents()?.size)
        assertEquals("legendary", sword[kind])
    }

    test("item: edit keeps what it does not change") {
        val item = item(Material.STICK, amount = 3) { lore("one") }
        item.edit {
            name("Wand")
            lore("two")
        }
        assertEquals(2, item.lore()?.size)
        assertEquals(3, item.amount)
        item.edit {
            name = null
            clearLore()
        }
        assertEquals(ItemStack.of(Material.STICK, 3), item)
        assertFalse(item.hasData(DataComponentTypes.CUSTOM_NAME))
    }
}
