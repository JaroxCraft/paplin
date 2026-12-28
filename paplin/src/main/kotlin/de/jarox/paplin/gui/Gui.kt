package de.jarox.paplin.gui

import de.jarox.paplin.event.listen
import de.jarox.paplin.event.unregister
import de.jarox.paplin.scheduler.runSync
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin

@DslMarker
public annotation class GuiDsl

/**
 * Creates a chest menu. Players cannot take or add items, buttons react to clicks.
 *
 * ```kotlin
 * val menu = gui(component("Warps"), rows = 3) {
 *     fill(item(Material.GRAY_STAINED_GLASS_PANE))
 *     button(row = 2, column = 5, item(Material.GRASS_BLOCK) { name("Spawn") }) {
 *         player.teleport(player.world.spawnLocation)
 *         player.closeInventory()
 *     }
 * }
 * menu.open(player)
 * ```
 *
 * Everyone who opens the same [Gui] sees the same content. Create one per player for personal content.
 *
 * @param rows from 1 to 6
 */
public fun Plugin.gui(
    title: Component,
    rows: Int,
    builder: Gui.() -> Unit,
): Gui = Gui(this, title, rows).apply(builder)

/** A click on a button. */
@GuiDsl
public class GuiClick(
    public val player: Player,
    public val type: ClickType,
    public val gui: Gui,
)

/** A chest menu, created with [gui]. It can be changed while players see it. */
@GuiDsl
public class Gui internal constructor(
    private val plugin: Plugin,
    title: Component,
    public val rows: Int,
) : InventoryHolder {
    init {
        require(rows in 1..MAX_ROWS) { "A GUI has 1 to $MAX_ROWS rows, not $rows" }
    }

    private val inventory = plugin.server.createInventory(this, rows * COLUMNS, title)
    private val buttons = arrayOfNulls<GuiClick.() -> Unit>(inventory.size)

    /** Everyone who has the menu open, with a new value for each time they open it. */
    private val viewers = mutableMapOf<Player, Any>()
    private var closeHandler: (Player) -> Unit = {}

    /** Only registered while someone has the menu open, so a forgotten menu costs nothing. */
    private var listeners = emptyList<Listener>()

    override fun getInventory(): Inventory = inventory

    /** Puts an item without a function into a slot. Rows and columns start at 1 in the top left corner. */
    public fun item(
        row: Int,
        column: Int,
        item: ItemStack?,
    ) {
        set(slot(row, column), item, null)
    }

    /**
     * Puts a button into a slot. Rows and columns start at 1 in the top left corner.
     *
     * [onClick] runs with the next tick, if the player has not closed the menu since. So it may close it or open another one.
     */
    public fun button(
        row: Int,
        column: Int,
        item: ItemStack,
        onClick: GuiClick.() -> Unit,
    ) {
        set(slot(row, column), item, onClick)
    }

    /** Puts [item] into all empty slots. */
    public fun fill(item: ItemStack) {
        for (slot in 0 until inventory.size) {
            if (inventory.getItem(slot) == null) inventory.setItem(slot, item)
        }
    }

    /** Removes all items and buttons, for example before you show another page. */
    public fun clear() {
        inventory.clear()
        buttons.fill(null)
    }

    /** Calls [handler] when a player closes the menu, leaves the server or opens another inventory. */
    public fun onClose(handler: (Player) -> Unit) {
        closeHandler = handler
    }

    /** Shows the menu to a player. In an event about an inventory, wrap this in `runSync { }`. */
    public fun open(player: Player) {
        // Null if another plugin cancelled it
        player.openInventory(inventory) ?: return
        viewers[player] = Any()
        if (listeners.isEmpty()) register()
    }

    private fun set(
        slot: Int,
        item: ItemStack?,
        onClick: (GuiClick.() -> Unit)?,
    ) {
        inventory.setItem(slot, item)
        buttons[slot] = onClick
    }

    private fun slot(
        row: Int,
        column: Int,
    ): Int {
        require(row in 1..rows && column in 1..COLUMNS) { "Row $row, column $column is outside of $rows rows and $COLUMNS columns" }
        return (row - 1) * COLUMNS + column - 1
    }

    private fun register() {
        listeners =
            listOf(
                // Also clicks in the player's own inventory: shift and double clicks there move items of the menu
                plugin.listen<InventoryClickEvent>(EventPriority.LOW) {
                    if (it.view.topInventory.holder !== this@Gui) return@listen
                    it.isCancelled = true
                    val onClick = buttons.getOrNull(it.rawSlot) ?: return@listen
                    val click = GuiClick(it.whoClicked as Player, it.click, this@Gui)
                    val session = viewers[click.player] ?: return@listen
                    plugin.runSync { if (viewers[click.player] === session) click.onClick() }
                },
                plugin.listen<InventoryDragEvent>(EventPriority.LOW) {
                    if (it.view.topInventory.holder === this@Gui) it.isCancelled = true
                },
                plugin.listen<InventoryCloseEvent> {
                    val player = it.player
                    if (it.inventory.holder === this@Gui && viewers.remove(player) != null) closed(player as Player)
                },
                // Without its listeners the menu would hand out its items
                plugin.listen<PluginDisableEvent> {
                    if (it.plugin == plugin) viewers.keys.toList().forEach(Player::closeInventory)
                },
            )
    }

    private fun closed(player: Player) {
        if (viewers.isEmpty()) {
            listeners.forEach(Listener::unregister)
            listeners = emptyList()
        }
        closeHandler(player)
    }

    private companion object {
        const val COLUMNS = 9
        const val MAX_ROWS = 6
    }
}
