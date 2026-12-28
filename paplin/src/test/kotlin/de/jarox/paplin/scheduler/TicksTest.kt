package de.jarox.paplin.scheduler

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class TicksTest :
    StringSpec({
        "20 ticks are one second" {
            20.ticks shouldBe 1.seconds
            1.seconds.inWholeTicks shouldBe 20
        }

        "partial ticks are rounded up" {
            1.milliseconds.inWholeTicks shouldBe 1
            51.milliseconds.inWholeTicks shouldBe 2
            Duration.ZERO.inWholeTicks shouldBe 0
        }
    })
