package de.jarox.paplin.scheduler

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

private const val MILLIS_PER_TICK = 50

/** This many server ticks as a [Duration], 20 ticks are one second. */
public val Int.ticks: Duration get() = toLong().ticks

/** This many server ticks as a [Duration], 20 ticks are one second. */
public val Long.ticks: Duration get() = (this * MILLIS_PER_TICK).milliseconds

/** The number of server ticks this lasts, rounded up so that a positive duration is never 0 ticks. */
public val Duration.inWholeTicks: Long
    get() = kotlin.math.ceil(toDouble(DurationUnit.MILLISECONDS) / MILLIS_PER_TICK).toLong()
