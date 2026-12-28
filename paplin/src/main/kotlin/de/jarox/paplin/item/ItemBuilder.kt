@file:Suppress("UnstableApiUsage")

package de.jarox.paplin.item

import de.jarox.paplin.chat.ComponentBuilder
import de.jarox.paplin.data.DataKey
import de.jarox.paplin.data.set
import io.papermc.paper.datacomponent.DataComponentType
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.ItemLore
import io.papermc.paper.datacomponent.item.TooltipDisplay
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack

@DslMarker
public annotation class ItemDsl

/**
 * Creates an item.
 *
 * ```kotlin
 * item(Material.DIAMOND_SWORD) {
 *     name("Excalibur") { color = NamedTextColor.GOLD }
 *     lore("Pulled from a stone")
 *     enchant(Enchantment.SHARPNESS, 5)
 * }
 * ```
 */
public inline fun item(
    material: Material,
    amount: Int = 1,
    builder: ItemBuilder.() -> Unit = {},
): ItemStack = ItemStack.of(material, amount).edit(builder)

/** Changes this item and returns it. */
public inline fun ItemStack.edit(builder: ItemBuilder.() -> Unit): ItemStack = ItemBuilder(this).apply(builder).build()

/** Changes an item. Use it through [item] or [edit]. */
@ItemDsl
public class ItemBuilder(
    private val stack: ItemStack,
) {
    private val lore =
        stack
            .getData(DataComponentTypes.LORE)
            ?.lines()
            .orEmpty()
            .toMutableList()

    /** The name, not in italics unless you set it. `null` restores the name of the material. */
    public var name: Component?
        get() = stack.getData(DataComponentTypes.CUSTOM_NAME)
        set(value) = setOrReset(DataComponentTypes.CUSTOM_NAME, value?.withoutItalic())

    /** Whether the item glows as if it was enchanted. `null` restores the default. */
    public var glowing: Boolean?
        get() = stack.getData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE)
        set(value) = setOrReset(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, value)

    /** The model from a resource pack. `null` restores the default. */
    public var model: Key?
        get() = stack.getData(DataComponentTypes.ITEM_MODEL)
        set(value) = setOrReset(DataComponentTypes.ITEM_MODEL, value)

    /** How many fit in one slot, from 1 to 99. */
    public var maxStackSize: Int
        get() = stack.maxStackSize
        set(value) = stack.setData(DataComponentTypes.MAX_STACK_SIZE, value)

    /** Whether the item never breaks. */
    public var unbreakable: Boolean
        get() = stack.hasData(DataComponentTypes.UNBREAKABLE)
        set(value) = if (value) stack.setData(DataComponentTypes.UNBREAKABLE) else stack.unsetData(DataComponentTypes.UNBREAKABLE)

    /** Sets the name with its own style. */
    public inline fun name(
        text: String,
        builder: ComponentBuilder.() -> Unit = {},
    ) {
        name = ComponentBuilder(Component.text(text)).apply(builder).build()
    }

    /** Adds a line below the name. */
    public inline fun lore(
        text: String,
        builder: ComponentBuilder.() -> Unit = {},
    ) {
        lore(ComponentBuilder(Component.text(text)).apply(builder).build())
    }

    /** Adds lines below the name, not in italics unless you set it. */
    public fun lore(vararg lines: Component) {
        lines.mapTo(lore) { it.withoutItalic() }
    }

    /** Removes all lines below the name. */
    public fun clearLore() {
        lore.clear()
    }

    /** Adds an enchantment. The level can be higher than normally possible. */
    public fun enchant(
        enchantment: Enchantment,
        level: Int = 1,
    ) {
        stack.addUnsafeEnchantment(enchantment, level)
    }

    /** Hides parts of the tooltip, for example [DataComponentTypes.ATTRIBUTE_MODIFIERS]. */
    public fun hide(vararg types: DataComponentType) {
        val hidden = stack.getData(DataComponentTypes.TOOLTIP_DISPLAY)?.hiddenComponents().orEmpty() + types
        stack.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hiddenComponents(hidden))
    }

    /** Saves a value of your plugin in the item. */
    public fun <T : Any> data(
        key: DataKey<T>,
        value: T,
    ) {
        stack[key] = value
    }

    /** Sets any [data component](https://docs.papermc.io/paper/dev/data-component-api/). */
    public fun <T : Any> component(
        type: DataComponentType.Valued<T>,
        value: T,
    ) {
        stack.setData(type, value)
    }

    @PublishedApi
    internal fun build(): ItemStack {
        if (lore.isEmpty()) {
            stack.resetData(DataComponentTypes.LORE)
        } else {
            stack.setData(DataComponentTypes.LORE, ItemLore.lore(lore))
        }
        return stack
    }

    private fun <T : Any> setOrReset(
        type: DataComponentType.Valued<T>,
        value: T?,
    ) {
        if (value == null) stack.resetData(type) else stack.setData(type, value)
    }

    private fun Component.withoutItalic() = decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
}
