package de.jarox.paplin.purpur

import de.jarox.paplin.event.listen
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.Plugin
import org.purpurmc.purpur.event.PlayerAFKEvent
import kotlin.time.Duration

/** Whether the player is away from the keyboard. On Paper always `false`, and setting it does nothing. */
public var Player.isAfk: Boolean
    get() = isPurpur && isAfk()
    set(value) {
        if (isPurpur) setAfk(value)
    }

/**
 * Calls [handler] when a player goes away from the keyboard or comes back.
 *
 * @return the listener, or `null` on Paper, which has no AFK detection
 */
public fun Plugin.onAfkChange(handler: (player: Player, isAfk: Boolean) -> Unit): Listener? {
    if (!isPurpur) return null
    return listen<PlayerAFKEvent>(ignoreCancelled = true) { handler(it.player, it.isGoingAfk) }
}

/**
 * Highlights a block for this player, visible through walls. Does nothing on Paper.
 *
 * @param text shown above the block
 */
public fun Player.highlightBlock(
    location: Location,
    duration: Duration,
    text: String = "",
    color: Color = Color.LIME,
) {
    if (isPurpur) sendBlockHighlight(location, duration.inWholeMilliseconds.toInt(), text, color.setAlpha(HIGHLIGHT_ALPHA).asARGB())
}

/** Removes all block highlights of this player. Does nothing on Paper. */
public fun Player.clearHighlights() {
    if (isPurpur) clearBlockHighlights()
}

private const val HIGHLIGHT_ALPHA = 128
