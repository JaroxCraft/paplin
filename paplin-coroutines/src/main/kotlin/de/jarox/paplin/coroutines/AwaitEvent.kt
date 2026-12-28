package de.jarox.paplin.coroutines

import de.jarox.paplin.event.listen
import de.jarox.paplin.event.unregister
import kotlinx.coroutines.suspendCancellableCoroutine
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.plugin.Plugin
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Waits for the next event of type [E] that matches [filter]. Combine it with `withTimeoutOrNull` to give up.
 *
 * ```kotlin
 * player.sendMessage(component("Click a block"))
 * val click = withTimeoutOrNull(30.seconds) {
 *     awaitEvent<PlayerInteractEvent> { it.player == player && it.clickedBlock != null }
 * }
 * ```
 *
 * On the main thread the coroutine continues inside the event, so it can still be cancelled or changed.
 */
public suspend inline fun <reified E : Event> Plugin.awaitEvent(
    priority: EventPriority = EventPriority.NORMAL,
    ignoreCancelled: Boolean = false,
    crossinline filter: (event: E) -> Boolean = { true },
): E =
    suspendCancellableCoroutine { continuation ->
        // Asynchronous events can arrive on several threads at once
        val received = AtomicBoolean()
        val listener =
            listen<E>(priority, ignoreCancelled) { event ->
                if (filter(event) && received.compareAndSet(false, true)) {
                    unregister()
                    continuation.resume(event)
                }
            }
        continuation.invokeOnCancellation { listener.unregister() }
    }
