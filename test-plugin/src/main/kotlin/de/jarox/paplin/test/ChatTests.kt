package de.jarox.paplin.test

import de.jarox.paplin.chat.component
import de.jarox.paplin.chat.playSound
import de.jarox.paplin.chat.showTitle
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.title.Title
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

fun ServerTests.chatTests() {
    test("chat: titles and sounds arrive at the audience") {
        var title: Title? = null
        var sound: Sound? = null
        val audience =
            object : Audience {
                override fun showTitle(received: Title) {
                    title = received
                }

                override fun playSound(
                    received: Sound,
                    emitter: Sound.Emitter,
                ) {
                    sound = received
                }
            }

        audience.showTitle(component("Go!"), stay = 1.seconds)
        audience.playSound(org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, pitch = 2f)

        assertEquals(component("Go!"), title?.title())
        assertEquals(1000, title?.times()?.stay()?.toMillis())
        assertEquals("minecraft:block.note_block.pling", sound?.name()?.asString())
    }
}
