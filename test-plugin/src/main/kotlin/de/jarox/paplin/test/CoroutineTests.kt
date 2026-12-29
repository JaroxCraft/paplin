package de.jarox.paplin.test

import de.jarox.paplin.coroutines.awaitEvent
import de.jarox.paplin.coroutines.launch
import de.jarox.paplin.coroutines.mainThread
import de.jarox.paplin.coroutines.scope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.bukkit.Bukkit
import org.bukkit.event.HandlerList
import org.bukkit.event.server.PluginDisableEvent
import java.util.Collections
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

fun ServerTests.coroutineTests() {
    test("coroutines: launch starts right away and returns to the main thread") {
        val threads = Collections.synchronizedList(mutableListOf<Boolean>())
        plugin.launch {
            threads += Bukkit.isPrimaryThread()
            withContext(Dispatchers.IO) {
                threads += Bukkit.isPrimaryThread()
                withContext(plugin.mainThread) { threads += Bukkit.isPrimaryThread() }
            }
            delay(50.milliseconds)
            threads += Bukkit.isPrimaryThread()
        }
        // The other thread can already be done here, so only the first entry is certain
        assertTrue(threads.first())
        wait(20)
        assertEquals(listOf(true, false, true, true), threads)
    }

    test("coroutines: a failure does not stop the others") {
        plugin.launch { error("Expected in the log, part of a test") }
        var ran = false
        plugin.launch { ran = true }
        assertTrue(ran)
    }

    test("coroutines: awaitEvent waits for a matching event") {
        val before = HandlerList.getRegisteredListeners(plugin).size
        var received: TestEvent? = null
        plugin.launch { received = plugin.awaitEvent<TestEvent> { it is SubTestEvent } }
        TestEvent().callEvent()
        assertNull(received)
        val event = SubTestEvent()
        event.callEvent()
        assertEquals(event, received)
        assertEquals(before, HandlerList.getRegisteredListeners(plugin).size)
    }

    test("coroutines: awaitEvent removes its listener after a timeout") {
        val before = HandlerList.getRegisteredListeners(plugin).size
        plugin.launch { withTimeoutOrNull(50.milliseconds) { plugin.awaitEvent<TestEvent>() } }
        assertEquals(before + 1, HandlerList.getRegisteredListeners(plugin).size)
        wait(10)
        assertEquals(before, HandlerList.getRegisteredListeners(plugin).size)
    }

    test("coroutines: disabling the plugin cancels them") {
        val scope = plugin.scope
        var cancelled = false
        plugin.launch {
            try {
                awaitCancellation()
            } catch (exception: CancellationException) {
                cancelled = true
                throw exception
            }
        }
        PluginDisableEvent(plugin).callEvent()
        assertTrue(cancelled)
        assertFalse(scope.isActive)
    }
}
