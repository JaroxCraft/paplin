package de.jarox.paplin.test

import de.jarox.paplin.chat.component
import de.jarox.paplin.scheduler.countdown
import de.jarox.paplin.scheduler.ticks
import de.jarox.paplin.scoreboard.sidebar
import de.jarox.paplin.scoreboard.team
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

fun ServerTests.scoreboardTests() {
    test("sidebar: lines are changed, added and removed in order") {
        val sidebar = sidebar(component("Title"), component("a"), component("b"), component("c"))

        fun shown(): List<Component?> {
            val objective = sidebar.scoreboard.objectives.single()
            return sidebar.scoreboard.entries
                .map(objective::getScore)
                .sortedByDescending { it.score }
                .map { it.customName() }
        }

        assertEquals(listOf<Component?>(component("a"), component("b"), component("c")), shown())
        sidebar[1] = component("B")
        assertEquals(listOf<Component?>(component("a"), component("B"), component("c")), shown())
        sidebar.lines = listOf(component("only"))
        assertEquals(listOf<Component?>(component("only")), shown())
        assertFailsWith<IllegalArgumentException> { sidebar.lines = List(16) { component("$it") } }
        assertEquals(listOf<Component?>(component("only")), shown())
    }

    test("sidebar: a new one replaces the old one of the same scoreboard") {
        val old = sidebar(component("Old"), component("a"), component("b"))
        val new = sidebar(component("New"), component("c"), scoreboard = old.scoreboard)
        assertEquals(
            component("New"),
            old.scoreboard.objectives
                .single()
                .displayName(),
        )
        val objective = new.scoreboard.objectives.single()
        assertEquals(listOf("line_0"), new.scoreboard.entries.filter { objective.getScore(it).isScoreSet })
    }

    test("team: the same name returns the same team") {
        val scoreboard = sidebar(component("Title")).scoreboard
        val team = scoreboard.team("hunters") { color(NamedTextColor.RED) }
        team.addEntry("Nico")
        val again = scoreboard.team("hunters")
        assertEquals(NamedTextColor.RED, again.color())
        assertTrue(again.hasEntry("Nico"))
        assertEquals(1, scoreboard.teams.size)
    }
}

fun ServerTests.countdownTests() {
    test("countdown: counts whole seconds, then finishes once") {
        val seconds = mutableListOf<Int>()
        var finished = 0
        val countdown = plugin.countdown(45.ticks, onSecond = { seconds += it }) { finished++ }
        wait(40)
        assertEquals(0, finished)
        assertTrue(countdown.isActive)
        wait(10)
        assertEquals(listOf(2, 1), seconds)
        assertEquals(1, finished)
        assertFalse(countdown.isActive)
    }

    test("countdown: pause stops the time, cancel ends it") {
        var finished = false
        val countdown = plugin.countdown(5.ticks) { finished = true }
        countdown.isPaused = true
        wait(10)
        assertEquals(5.ticks, countdown.left)
        countdown.isPaused = false
        wait(2)
        countdown.cancel()
        wait(10)
        assertFalse(finished)
        assertFalse(countdown.isActive)
    }
}
