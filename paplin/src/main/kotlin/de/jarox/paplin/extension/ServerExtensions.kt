package de.jarox.paplin.extension

import de.jarox.paplin.annotation.NMS
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Server
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.entity.Player

/** The running server. */
public val server: Server get() = Bukkit.getServer()

/** The running server with access to its internals. */
@NMS
public val craftServer: CraftServer get() = server as CraftServer

/** All players on the server. This is a live view: copy it before you kick or teleport between servers in a loop. */
public val onlinePlayers: Collection<Player> get() = server.onlinePlayers

/** Sends [message] to all players and the console. */
public fun broadcast(message: Component) {
    server.sendMessage(message)
}
