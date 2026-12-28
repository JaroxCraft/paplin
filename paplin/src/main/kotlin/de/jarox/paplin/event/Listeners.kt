package de.jarox.paplin.event

import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.plugin.Plugin

/**
 * Calls [handler] for every event of type [E] until the plugin is disabled or the returned listener is
 * [unregistered][unregister].
 *
 * ```kotlin
 * listen<PlayerJoinEvent> { it.player.sendMessage(component("Welcome!")) }
 *
 * // Only the next one
 * listen<BlockBreakEvent> {
 *     broadcast(component("First block!"))
 *     unregister()
 * }
 * ```
 *
 * @param priority when to run compared to other listeners, [EventPriority.MONITOR] last
 * @param ignoreCancelled whether to skip events another listener has cancelled
 */
public inline fun <reified E : Event> Plugin.listen(
    priority: EventPriority = EventPriority.NORMAL,
    ignoreCancelled: Boolean = false,
    crossinline handler: Listener.(event: E) -> Unit,
): Listener {
    val listener = object : Listener {}
    // Subclasses can share the handler list of their parent, so events of other types arrive here too.
    server.pluginManager.registerEvent(
        E::class.java,
        listener,
        priority,
        { _, event -> if (event is E) listener.handler(event) },
        this,
        ignoreCancelled,
    )
    return listener
}

/** Removes this listener from all events. */
public fun Listener.unregister() {
    HandlerList.unregisterAll(this)
}
