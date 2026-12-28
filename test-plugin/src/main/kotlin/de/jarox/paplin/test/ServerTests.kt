package de.jarox.paplin.test

import org.bukkit.plugin.Plugin
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.startCoroutine
import kotlin.coroutines.suspendCoroutine

/** Collects the tests of one feature. They run one after the other on the main thread. */
class ServerTests(
    val plugin: Plugin,
) {
    private val tests = mutableListOf<Pair<String, suspend () -> Unit>>()

    fun test(
        name: String,
        block: suspend () -> Unit,
    ) {
        tests += name to block
    }

    /** Continues after [ticks] server ticks. */
    suspend fun wait(ticks: Long) =
        suspendCoroutine { continuation ->
            plugin.server.scheduler.runTaskLater(plugin, Runnable { continuation.resume(Unit) }, ticks)
        }

    /** Runs all tests and passes one line per test to [onDone]. */
    fun run(onDone: (List<String>) -> Unit) {
        val runAll: suspend () -> List<String> = {
            tests.map { (name, block) ->
                runCatching { block() }.fold(
                    onSuccess = { "ok     $name" },
                    onFailure = {
                        plugin.logger.log(java.util.logging.Level.SEVERE, "Test failed: $name", it)
                        "FAILED $name: $it"
                    },
                )
            }
        }
        runAll.startCoroutine(Continuation(EmptyCoroutineContext) { onDone(it.getOrThrow()) })
    }
}
