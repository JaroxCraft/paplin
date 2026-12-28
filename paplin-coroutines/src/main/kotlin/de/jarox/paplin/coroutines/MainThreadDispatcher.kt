package de.jarox.paplin.coroutines

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.bukkit.plugin.Plugin
import kotlin.coroutines.CoroutineContext

/** Runs coroutines on the main thread: right away if they are already there, otherwise with the next tick. */
internal class MainThreadDispatcher(
    private val plugin: Plugin,
) : CoroutineDispatcher() {
    override fun isDispatchNeeded(context: CoroutineContext): Boolean = !plugin.server.isPrimaryThread

    override fun dispatch(
        context: CoroutineContext,
        block: Runnable,
    ) {
        if (plugin.isEnabled) {
            plugin.server.scheduler.runTask(plugin, block)
        } else {
            // The scheduler rejects disabled plugins. The coroutine still has to resume once to run its finally blocks.
            context.cancel()
            Dispatchers.IO.dispatch(context, block)
        }
    }

    override fun toString(): String = "MainThreadDispatcher(${plugin.name})"
}
