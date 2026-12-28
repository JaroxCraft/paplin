package de.jarox.paplin.scheduler

import org.bukkit.plugin.Plugin
import kotlin.time.Duration

/**
 * Counts down on the main thread.
 *
 * ```kotlin
 * countdown(10.seconds, onSecond = { left -> server.showTitle(component("$left")) }) {
 *     startGame()
 * }
 * ```
 *
 * @param onSecond called whenever a whole number of seconds is left: 10, 9, … 1
 * @param onFinish called when the time is up, not after [Countdown.cancel]
 */
public fun Plugin.countdown(
    duration: Duration,
    onSecond: (left: Int) -> Unit = {},
    onFinish: () -> Unit,
): Countdown = Countdown(this, duration.inWholeTicks, onSecond, onFinish)

/** A running countdown, created with [countdown]. */
public class Countdown internal constructor(
    plugin: Plugin,
    private var ticksLeft: Long,
    private val onSecond: (left: Int) -> Unit,
    private val onFinish: () -> Unit,
) {
    /** While `true` the time stands still. */
    public var isPaused: Boolean = false

    /** The time left, [Duration.ZERO] once it has finished. */
    public val left: Duration get() = ticksLeft.ticks

    /** Whether the countdown is neither finished nor cancelled. A paused one is still active. */
    public val isActive: Boolean get() = !task.isCancelled

    private val task = plugin.runTimer(interval = 1.ticks) { if (!isPaused) tick() }

    /** Stops the countdown without calling `onFinish`. */
    public fun cancel() {
        task.cancel()
    }

    private fun tick() {
        if (ticksLeft <= 0) {
            task.cancel()
            onFinish()
            return
        }
        if (ticksLeft % TICKS_PER_SECOND == 0L) onSecond((ticksLeft / TICKS_PER_SECOND).toInt())
        ticksLeft--
    }

    private companion object {
        const val TICKS_PER_SECOND = 20
    }
}
