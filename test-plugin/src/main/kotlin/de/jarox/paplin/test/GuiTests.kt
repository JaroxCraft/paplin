package de.jarox.paplin.test

import de.jarox.paplin.chat.component
import de.jarox.paplin.gui.Gui
import de.jarox.paplin.gui.gui
import de.jarox.paplin.item.item
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.InventoryView
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Stands in for a player who has [gui] open. */
private class Viewer(
    gui: Gui,
) {
    val view: InventoryView =
        fake { method, _ ->
            when (method) {
                "getTopInventory", "getInventory" -> gui.inventory
                "getPlayer" -> player
                "convertSlot" -> 0
                else -> null
            }
        }
    val player: Player = fake { method, _ -> if (method == "openInventory") view else null }

    fun click(rawSlot: Int) =
        InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, rawSlot, ClickType.LEFT, InventoryAction.PICKUP_ALL)
            .also { it.callEvent() }

    fun close() = InventoryCloseEvent(view).callEvent()
}

fun ServerTests.guiTests() {
    fun listeners() = HandlerList.getRegisteredListeners(plugin).size

    test("gui: buttons react, items stay") {
        var clicks = 0
        val menu =
            plugin.gui(component("Menu"), rows = 2) {
                button(row = 1, column = 3, item(Material.STONE)) { clicks++ }
                fill(item(Material.GLASS))
            }
        val viewer = Viewer(menu)
        menu.open(viewer.player)

        assertTrue(viewer.click(2).isCancelled)
        assertTrue(viewer.click(5).isCancelled)
        assertTrue(viewer.click(30).isCancelled, "own inventory")
        wait(2)
        assertEquals(1, clicks)
        assertEquals(Material.STONE, menu.inventory.getItem(2)?.type)
        assertEquals(Material.GLASS, menu.inventory.getItem(17)?.type)
        viewer.close()
    }

    test("gui: closing drops pending clicks and all listeners") {
        val before = listeners()
        var clicks = 0
        var closed = 0
        val menu =
            plugin.gui(component("Menu"), rows = 1) {
                button(row = 1, column = 1, item(Material.STONE)) { clicks++ }
                onClose { closed++ }
            }
        val viewer = Viewer(menu)
        menu.open(viewer.player)
        assertTrue(listeners() > before)
        viewer.click(0)
        viewer.close()
        wait(2)
        assertEquals(0, clicks)
        assertEquals(1, closed)
        assertEquals(before, listeners())
    }

    test("gui: a click does not survive closing and opening again") {
        var clicks = 0
        val menu = plugin.gui(component("Menu"), rows = 1) { button(row = 1, column = 1, item(Material.STONE)) { clicks++ } }
        val viewer = Viewer(menu)
        menu.open(viewer.player)
        viewer.click(0)
        viewer.close()
        menu.open(viewer.player)
        wait(2)
        assertEquals(0, clicks)
        viewer.click(0)
        wait(2)
        assertEquals(1, clicks)
        viewer.close()
    }

    test("gui: slots outside of the menu are rejected") {
        assertFailsWith<IllegalArgumentException> { plugin.gui(component("Menu"), rows = 7) {} }
        assertFailsWith<IllegalArgumentException> { plugin.gui(component("Menu"), rows = 1) { item(2, 1, null) } }
    }
}
