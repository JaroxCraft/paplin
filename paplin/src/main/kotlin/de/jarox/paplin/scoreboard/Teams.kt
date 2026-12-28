package de.jarox.paplin.scoreboard

import org.bukkit.Bukkit
import org.bukkit.scoreboard.Scoreboard
import org.bukkit.scoreboard.Team

/** The scoreboard of the `/scoreboard` and `/team` commands. The server saves it, players see it by default. */
public val mainScoreboard: Scoreboard get() = Bukkit.getScoreboardManager().mainScoreboard

/**
 * Returns the team with this name and creates it if necessary. A player is in one team per scoreboard, so adding them to
 * another one moves them.
 *
 * ```kotlin
 * val hunters = mainScoreboard.team("hunters") {
 *     color(NamedTextColor.RED)
 *     prefix(component("Hunter "))
 *     setAllowFriendlyFire(false)
 * }
 * hunters.addPlayer(player)
 * ```
 */
public inline fun Scoreboard.team(
    name: String,
    configure: Team.() -> Unit = {},
): Team = (getTeam(name) ?: registerNewTeam(name)).apply(configure)
