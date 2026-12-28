package de.jarox.paplin.test

import de.jarox.paplin.purpur.canBeRidden
import de.jarox.paplin.purpur.fireImmune
import de.jarox.paplin.purpur.isPurpur
import de.jarox.paplin.purpur.onAfkChange
import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import org.bukkit.entity.Pig
import org.bukkit.entity.Player
import org.bukkit.event.Event
import java.lang.reflect.Proxy
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

/** This module compiles against Paper like most plugins, so Purpur itself is only reachable by reflection. */
fun ServerTests.purpurTests() {
    test("purpur: the server is recognized") {
        assertEquals(System.getProperty("paplin.test.server") == "Purpur", isPurpur)
    }

    test("purpur: entity extensions work on both servers") {
        val world = Bukkit.getWorlds().first()
        val pig = world.spawn(world.spawnLocation, Pig::class.java)
        assertFalse(pig.canBeRidden)
        pig.fireImmune(true)
        if (isPurpur) assertEquals(true, Entity::class.java.getMethod("isImmuneToFire").invoke(pig))
        pig.remove()
    }

    test("purpur: AFK changes are reported on Purpur only") {
        var afk: Boolean? = null
        val listener = plugin.onAfkChange { _, isAfk -> afk = isAfk }
        if (!isPurpur) {
            assertNull(listener)
        } else {
            val player = Proxy.newProxyInstance(Player::class.java.classLoader, arrayOf(Player::class.java)) { _, _, _ -> null }
            val event = Class.forName("org.purpurmc.purpur.event.PlayerAFKEvent").constructors.single()
            (event.newInstance(player, true, false, null, false) as Event).callEvent()
            assertEquals(true, afk)
        }
    }
}
