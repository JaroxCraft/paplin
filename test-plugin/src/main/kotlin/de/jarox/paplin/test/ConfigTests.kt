package de.jarox.paplin.test

import de.jarox.paplin.chat.mini
import de.jarox.paplin.config.ConfigFile
import de.jarox.paplin.config.MiniMessageSerializer
import de.jarox.paplin.config.configFile
import kotlin.test.assertEquals

fun ServerTests.configTests() {
    test("config: a file in the plugin folder is written and read again") {
        plugin.dataFolder.resolve("limits.yml").delete()
        plugin.configFile("limits.yml", mapOf("homes" to 3)).update { it + ("warps" to 5) }
        assertEquals(mapOf("homes" to 3, "warps" to 5), plugin.configFile("limits.yml", emptyMap<String, Int>()).value)
    }

    test("config: components are saved as MiniMessage") {
        val path = plugin.dataFolder.toPath().resolve("welcome.yml")
        path.toFile().delete()
        val welcome = mini("<green>Welcome!")
        ConfigFile(path, MiniMessageSerializer, welcome)
        assertEquals(welcome, ConfigFile(path, MiniMessageSerializer, mini("")).value)
    }
}
