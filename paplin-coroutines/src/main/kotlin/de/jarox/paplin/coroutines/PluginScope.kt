package de.jarox.paplin.coroutines

import de.jarox.paplin.event.listen
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.plugin.Plugin
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level
import kotlin.coroutines.ContinuationInterceptor

private val scopes = ConcurrentHashMap<Plugin, CoroutineScope>()

/**
 * The scope for all coroutines of this plugin. They run on the main thread unless you change the dispatcher, are
 * cancelled when the plugin is disabled, and an exception in one of them is logged and does not stop the others.
 *
 * @throws IllegalStateException if the plugin is not enabled
 */
public val Plugin.scope: CoroutineScope
    get() {
        check(isEnabled) { "$name is not enabled, coroutines can start in enable()" }
        return scopes.computeIfAbsent(this, ::createScope)
    }

/** The dispatcher for the main thread, where the Paper API can be used: `withContext(plugin.mainThread) { }`. */
public val Plugin.mainThread: CoroutineDispatcher
    get() = scope.coroutineContext[ContinuationInterceptor] as CoroutineDispatcher

/**
 * Starts a coroutine on the main thread. If this is the main thread, it runs right away until it first suspends.
 *
 * ```kotlin
 * launch {
 *     val stats = withContext(Dispatchers.IO) { database.load(player.uniqueId) }
 *     delay(1.seconds)
 *     player.sendMessage(component("${stats.kills} kills"))
 * }
 * ```
 */
public fun Plugin.launch(block: suspend CoroutineScope.() -> Unit): Job = scope.launch(block = block)

private fun createScope(plugin: Plugin): CoroutineScope {
    val scope =
        CoroutineScope(
            SupervisorJob() +
                MainThreadDispatcher(plugin) +
                CoroutineExceptionHandler { _, exception ->
                    plugin.logger.log(Level.SEVERE, "Exception in a coroutine", exception)
                },
        )
    plugin.listen<PluginDisableEvent> {
        if (it.plugin == plugin) {
            scopes.remove(plugin)
            scope.cancel()
        }
    }
    return scope
}
