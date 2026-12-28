package de.jarox.paplin.test

import de.jarox.paplin.data.contains
import de.jarox.paplin.data.dataKey
import de.jarox.paplin.data.get
import de.jarox.paplin.data.set
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

fun ServerTests.dataTests() {
    test("data: values are saved and removed") {
        val world = Bukkit.getWorlds().first()
        val coins = plugin.dataKey<Int>("coins")
        assertNull(world[coins])
        world[coins] = (world[coins] ?: 0) + 10
        assertEquals(10, world[coins])
        world[coins] = null
        assertFalse(coins in world)
    }

    test("data: items keep values when they are cloned") {
        val owner = plugin.dataKey<UUID>("owner")
        val bound = plugin.dataKey<Boolean>("bound")
        val id = UUID.randomUUID()
        val item = ItemStack.of(Material.STICK)
        item[owner] = id
        item[bound] = true
        val copy = ItemStack.deserializeBytes(item.serializeAsBytes())
        assertEquals(id, copy[owner])
        assertTrue(copy[bound] == true)
    }

    test("data: a type without a data type is rejected") {
        assertFailsWith<IllegalArgumentException> { plugin.dataKey<Material>("material") }
    }
}
