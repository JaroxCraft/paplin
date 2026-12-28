package de.jarox.paplin.chat

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/**
 * Shows a title in the middle of the screen. Works for a player, a world or the whole [server][org.bukkit.Server].
 *
 * ```kotlin
 * player.showTitle(component("Go!"), stay = 1.seconds)
 * ```
 */
public fun Audience.showTitle(
    title: Component,
    subtitle: Component = Component.empty(),
    fadeIn: Duration = 500.milliseconds,
    stay: Duration = 3.seconds,
    fadeOut: Duration = 500.milliseconds,
) {
    val times = Title.Times.times(fadeIn.toJavaDuration(), stay.toJavaDuration(), fadeOut.toJavaDuration())
    showTitle(Title.title(title, subtitle, times))
}

/**
 * Plays a sound that follows the listener.
 *
 * @param volume above 1 the sound is not louder, but audible from further away
 * @param pitch the speed, from 0.5 to 2
 */
public fun Audience.playSound(
    sound: org.bukkit.Sound,
    volume: Float = 1f,
    pitch: Float = 1f,
    source: Sound.Source = Sound.Source.MASTER,
) {
    playSound(Sound.sound(sound, source, volume, pitch), Sound.Emitter.self())
}

/**
 * Creates a boss bar. Show it with `player.showBossBar(bar)`, changes to its name or progress are sent to everyone who
 * sees it.
 *
 * @param progress from 0 to 1
 */
public fun bossBar(
    name: Component,
    progress: Float = 1f,
    color: BossBar.Color = BossBar.Color.WHITE,
    overlay: BossBar.Overlay = BossBar.Overlay.PROGRESS,
): BossBar = BossBar.bossBar(name, progress, color, overlay)
