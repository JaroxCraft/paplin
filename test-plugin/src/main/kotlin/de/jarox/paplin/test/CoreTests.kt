package de.jarox.paplin.test

import de.jarox.paplin.event.listen
import de.jarox.paplin.event.unregister
import de.jarox.paplin.scheduler.runAsync
import de.jarox.paplin.scheduler.runSync
import de.jarox.paplin.scheduler.runTimer
import de.jarox.paplin.scheduler.ticks
import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.integerArgument
import dev.jorel.commandapi.kotlindsl.literalArgument
import org.bukkit.Bukkit
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import kotlin.test.assertEquals
import kotlin.test.assertFalse

fun ServerTests.commandTests() {
    var sum = 0
    commandTree("paplintest") {
        literalArgument("add") {
            integerArgument("amount") {
                anyExecutor { _, args -> sum += args["amount"] as Int }
            }
        }
    }

    test("command: arguments reach the executor") {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "paplintest add 5")
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "paplintest add 7")
        assertEquals(12, sum)
    }
}

open class TestEvent : Event() {
    override fun getHandlers() = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}

class SubTestEvent : TestEvent()

fun ServerTests.eventTests() {
    test("event: a listener is called until it is unregistered") {
        var calls = 0
        val listener = plugin.listen<TestEvent> { calls++ }
        TestEvent().callEvent()
        listener.unregister()
        TestEvent().callEvent()
        assertEquals(1, calls)
    }

    test("event: a listener can unregister itself") {
        var calls = 0
        plugin.listen<TestEvent> {
            calls++
            unregister()
        }
        TestEvent().callEvent()
        TestEvent().callEvent()
        assertEquals(1, calls)
    }

    test("event: a listener for a subclass ignores its parent") {
        var calls = 0
        plugin.listen<SubTestEvent> { calls++ }
        TestEvent().callEvent()
        SubTestEvent().callEvent()
        assertEquals(1, calls)
    }
}

fun ServerTests.schedulerTests() {
    test("scheduler: runSync waits for the delay") {
        var done = false
        plugin.runSync(delay = 5.ticks) { done = true }
        wait(3)
        assertFalse(done)
        wait(3)
        assertEquals(true, done)
    }

    test("scheduler: runTimer repeats until cancelled") {
        var calls = 0
        val task = plugin.runTimer(interval = 2.ticks) { calls++ }
        wait(10)
        task.cancel()
        val before = calls
        wait(5)
        assertEquals(before, calls)
        assertEquals(true, before in 4..6)
    }

    test("scheduler: a timer can cancel itself") {
        var calls = 0
        plugin.runTimer(interval = 1.ticks) { if (++calls == 3) cancel() }
        wait(8)
        assertEquals(3, calls)
    }

    test("scheduler: runAsync leaves the main thread") {
        val primary = java.util.concurrent.CompletableFuture<Boolean>()
        plugin.runAsync { primary.complete(Bukkit.isPrimaryThread()) }
        wait(5)
        assertFalse(primary.getNow(true))
    }
}
