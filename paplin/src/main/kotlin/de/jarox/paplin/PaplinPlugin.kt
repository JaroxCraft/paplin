package de.jarox.paplin

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIPaperConfig
import org.bukkit.plugin.java.JavaPlugin

/**
 * Base class for the main class of a plugin. It starts and stops the CommandAPI, so commands can be registered in
 * [enable].
 *
 * ```kotlin
 * class MyPlugin : PaplinPlugin() {
 *     override fun enable() {
 *         listen<PlayerJoinEvent> { it.player.sendMessage(component("Welcome!")) }
 *     }
 * }
 * ```
 */
public abstract class PaplinPlugin : JavaPlugin() {
    /** Called while the server loads plugins, before the worlds exist. */
    public open fun load() {}

    /** Called when the plugin is enabled: register commands and listeners here. */
    public open fun enable() {}

    /** Called when the plugin is disabled, also if [enable] failed. */
    public open fun disable() {}

    final override fun onLoad() {
        CommandAPI.onLoad(CommandAPIPaperConfig(this))
        load()
    }

    final override fun onEnable() {
        CommandAPI.onEnable()
        enable()
    }

    final override fun onDisable() {
        try {
            disable()
        } finally {
            CommandAPI.onDisable()
        }
    }
}
