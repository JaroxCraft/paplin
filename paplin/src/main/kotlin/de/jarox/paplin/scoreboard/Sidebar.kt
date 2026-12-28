package de.jarox.paplin.scoreboard

import io.papermc.paper.scoreboard.numbers.NumberFormat
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.scoreboard.Criteria
import org.bukkit.scoreboard.DisplaySlot
import org.bukkit.scoreboard.Scoreboard

/**
 * Creates a list at the right side of the screen.
 *
 * ```kotlin
 * val sidebar = sidebar(component("Manhunt"), component("Hunters: 3"), component("Time: 0:00"))
 * sidebar.show(player)
 * sidebar[1] = component("Time: 0:01")
 * ```
 *
 * A player sees one scoreboard at a time, including its teams with their colors. To keep the teams of another scoreboard,
 * pass it as [scoreboard]. With [mainScoreboard] everyone who has no other one sees the sidebar right away.
 *
 * A scoreboard has one sidebar, a new one replaces it.
 *
 * @param lines at most 15
 */
public fun sidebar(
    title: Component,
    vararg lines: Component,
    scoreboard: Scoreboard = Bukkit.getScoreboardManager().newScoreboard,
): Sidebar = Sidebar(scoreboard, title).apply { this.lines = lines.asList() }

/** A list at the right side of the screen, created with [sidebar]. Changes are visible right away. */
public class Sidebar internal constructor(
    public val scoreboard: Scoreboard,
    title: Component,
) {
    init {
        // The server saves the main scoreboard, so the sidebar of the last start is still there
        scoreboard.getObjective(OBJECTIVE)?.unregister()
    }

    private val objective =
        scoreboard.registerNewObjective(OBJECTIVE, Criteria.DUMMY, title).apply {
            displaySlot = DisplaySlot.SIDEBAR
            numberFormat(NumberFormat.blank())
        }

    /** The text above the lines. */
    public var title: Component
        get() = objective.displayName()
        set(value) = objective.displayName(value)

    /** The text of all lines from top to bottom, at most 15. Only lines that differ are sent to the players. */
    public var lines: List<Component> = emptyList()
        set(value) {
            require(value.size <= MAX_LINES) { "A sidebar has at most $MAX_LINES lines, not ${value.size}" }
            val old = field
            field = value.toList()
            for (index in value.indices) {
                if (value[index] != old.getOrNull(index)) write(index)
            }
            for (index in value.size until old.size) score(index).resetScore()
        }

    /** Changes one line, starting at 0. */
    public operator fun set(
        index: Int,
        line: Component,
    ) {
        lines = lines.toMutableList().also { it[index] = line }
    }

    /** Shows the sidebar to a player, in place of the scoreboard they see now. */
    public fun show(player: Player) {
        player.scoreboard = scoreboard
    }

    /** Shows the [mainScoreboard] to a player again. */
    public fun hide(player: Player) {
        if (player.scoreboard == scoreboard) player.scoreboard = mainScoreboard
    }

    /** Removes the sidebar for everyone. It cannot be used afterwards. */
    public fun remove() {
        objective.unregister()
    }

    private fun write(index: Int) {
        score(index).apply {
            // Higher scores are further up
            score = MAX_LINES - index
            customName(lines[index])
        }
    }

    private fun score(index: Int) = objective.getScore("line_$index")

    private companion object {
        const val MAX_LINES = 15
        const val OBJECTIVE = "paplin_sidebar"
    }
}
