package de.jarox.paplin.chat

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration

@DslMarker
public annotation class ComponentDsl

/**
 * Creates a text component.
 *
 * ```kotlin
 * component("Hello ") {
 *     color = NamedTextColor.GRAY
 *     text(player.name) { bold = true }
 * }
 * ```
 */
public inline fun component(
    text: String = "",
    builder: ComponentBuilder.() -> Unit = {},
): Component = component(Component.text(text), builder)

/** Creates a component that starts with [base]. Styles that are not set in [builder] stay as they are. */
public inline fun component(
    base: Component,
    builder: ComponentBuilder.() -> Unit,
): Component = ComponentBuilder(base).apply(builder).build()

/** Styles a component and appends others to it, which inherit its style. Use it through [component]. */
@ComponentDsl
public class ComponentBuilder(
    private val base: Component,
) {
    private val children = mutableListOf<Component>()

    public var bold: Boolean? = null
    public var italic: Boolean? = null
    public var underlined: Boolean? = null
    public var strikethrough: Boolean? = null
    public var obfuscated: Boolean? = null
    public var color: TextColor? = null

    /** Shown while the mouse is over the text. */
    public var hover: Component? = null

    /** What a click on the text does, for example [runCommand]. */
    public var click: ClickEvent<*>? = null

    /** Shows [text] while the mouse is over this text. */
    public inline fun hover(
        text: String,
        builder: ComponentBuilder.() -> Unit = {},
    ) {
        hover = ComponentBuilder(Component.text(text)).apply(builder).build()
    }

    /** Runs a command as the player who clicks, for example `/spawn`. */
    public fun runCommand(command: String) {
        click = ClickEvent.runCommand(command)
    }

    /** Puts a command or text into the chat input of the player who clicks. */
    public fun suggestCommand(command: String) {
        click = ClickEvent.suggestCommand(command)
    }

    /** Asks the player who clicks to open a website. */
    public fun openUrl(url: String) {
        click = ClickEvent.openUrl(url)
    }

    /** Copies [text] to the clipboard of the player who clicks. */
    public fun copyToClipboard(text: String) {
        click = ClickEvent.copyToClipboard(text)
    }

    /** Appends [text] with its own style. */
    public inline fun text(
        text: String,
        builder: ComponentBuilder.() -> Unit = {},
    ) {
        append(ComponentBuilder(Component.text(text)).apply(builder).build())
    }

    /** Appends an existing component. */
    public fun append(component: Component) {
        children += component
    }

    /** Continues on the next line. */
    public fun newLine() {
        append(Component.newline())
    }

    /** Leaves one line empty. */
    public fun emptyLine() {
        newLine()
        newLine()
    }

    public fun build(): Component {
        val style =
            base.style().edit { style ->
                color?.let(style::color)
                hover?.let(style::hoverEvent)
                click?.let(style::clickEvent)
                bold?.let { style.decoration(TextDecoration.BOLD, it) }
                italic?.let { style.decoration(TextDecoration.ITALIC, it) }
                underlined?.let { style.decoration(TextDecoration.UNDERLINED, it) }
                strikethrough?.let { style.decoration(TextDecoration.STRIKETHROUGH, it) }
                obfuscated?.let { style.decoration(TextDecoration.OBFUSCATED, it) }
            }
        return base.style(style).append(children)
    }
}
