package de.jarox.paplin.chat

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder

/**
 * Parses a text in the [MiniMessage format](https://docs.papermc.io/adventure/minimessage/format/).
 *
 * ```kotlin
 * mini("<gold><name></gold> has <coins> coins", "name" to player.displayName(), "coins" to 42)
 * ```
 *
 * @param placeholders tag names and what replaces them. Tags inside a value are not parsed, so text from players is
 * safe here, but never inside [text].
 */
public fun mini(
    text: String,
    vararg placeholders: Pair<String, Any>,
): Component =
    MiniMessage.miniMessage().deserialize(
        text,
        *Array(placeholders.size) {
            val (name, value) = placeholders[it]
            if (value is ComponentLike) Placeholder.component(name, value) else Placeholder.unparsed(name, value.toString())
        },
    )
