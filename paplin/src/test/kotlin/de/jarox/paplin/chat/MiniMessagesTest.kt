package de.jarox.paplin.chat

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

class MiniMessagesTest :
    StringSpec({
        "components keep their style" {
            mini("<name>", "name" to Component.text("Nico", NamedTextColor.RED)) shouldBe
                Component.text("Nico", NamedTextColor.RED)
        }

        "tags inside a value stay text" {
            val message = mini("<coins>: <text>", "coins" to 42, "text" to "<red>hi")
            PlainTextComponentSerializer.plainText().serialize(message) shouldBe "42: <red>hi"
        }
    })
