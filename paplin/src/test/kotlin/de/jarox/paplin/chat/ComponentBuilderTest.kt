package de.jarox.paplin.chat

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration

class ComponentBuilderTest :
    StringSpec({
        "children keep their order and inherit the style" {
            component("a") {
                color = NamedTextColor.RED
                text("b") { bold = true }
                append(Component.text("c"))
            } shouldBe
                Component
                    .text("a", NamedTextColor.RED)
                    .append(Component.text("b").decorate(TextDecoration.BOLD))
                    .append(Component.text("c"))
        }

        "styles that are not set keep the style of the base" {
            val base = Component.text("a", NamedTextColor.RED, TextDecoration.BOLD)
            component(base) { italic = true } shouldBe base.decorate(TextDecoration.ITALIC)
        }

        "false switches a decoration off instead of inheriting it" {
            component("a") { italic = false } shouldBe Component.text("a").decoration(TextDecoration.ITALIC, false)
        }
    })
