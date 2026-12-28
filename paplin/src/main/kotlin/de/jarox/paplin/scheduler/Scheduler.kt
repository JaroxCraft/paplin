package de.jarox.paplin.scheduler

import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import kotlin.time.Duration

/**
 * Runs [block] on the main thread with the next tick, or after [delay].
 *
 * ```kotlin
 * runSync(delay = 3.seconds) { player.health = 20.0 }
 * ```
 */
public fun Plugin.runSync(
    delay: Duration = Duration.ZERO,
    block: () -> Unit,
): BukkitTask = server.scheduler.runTaskLater(this, block, delay.inWholeTicks)

/**
 * Runs [block] off the main thread, right away or after [delay]. Most of the Paper API must not be used there: go
 * back with [runSync] first.
 */
public fun Plugin.runAsync(
    delay: Duration = Duration.ZERO,
    block: () -> Unit,
): BukkitTask = server.scheduler.runTaskLaterAsynchronously(this, block, delay.inWholeTicks)

/**
 * Runs [block] on the main thread every [interval], for the first time after [delay]. Stop it with `cancel()` inside
 * the block or on the returned task.
 *
 * ```kotlin
 * var left = 5
 * runTimer(interval = 1.seconds) {
 *     if (left == 0) cancel() else broadcast(component("${left--}"))
 * }
 * ```
 */
public fun Plugin.runTimer(
    interval: Duration,
    delay: Duration = Duration.ZERO,
    block: BukkitRunnable.() -> Unit,
): BukkitTask = runnable(block).runTaskTimer(this, delay.inWholeTicks, interval.inWholeTicks)

/** Like [runTimer], but off the main thread. A run can start before the previous one has ended. */
public fun Plugin.runAsyncTimer(
    interval: Duration,
    delay: Duration = Duration.ZERO,
    block: BukkitRunnable.() -> Unit,
): BukkitTask = runnable(block).runTaskTimerAsynchronously(this, delay.inWholeTicks, interval.inWholeTicks)

private fun runnable(block: BukkitRunnable.() -> Unit) =
    object : BukkitRunnable() {
        override fun run() = block()
    }
