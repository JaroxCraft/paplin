package de.jarox.paplin.data

import io.papermc.paper.persistence.PersistentDataViewHolder
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataHolder
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.Plugin
import java.util.UUID

/** The name and type of a value that Minecraft saves with a player, entity, item, chunk or world. */
public class DataKey<T : Any>(
    public val key: NamespacedKey,
    public val type: PersistentDataType<*, T>,
)

/**
 * Creates a key for numbers, [String], [Boolean], [UUID] and arrays of [Byte], [Int] and [Long].
 *
 * ```kotlin
 * val coins = dataKey<Int>("coins")
 * player[coins] = (player[coins] ?: 0) + 10
 * ```
 *
 * @param name lower case letters, digits and `_-./`. The value is lost for the plugin when you change it.
 * @throws IllegalArgumentException if [T] is another type: pass its [PersistentDataType] as well
 */
public inline fun <reified T : Any> Plugin.dataKey(name: String): DataKey<T> = dataKey(name, dataType(T::class.javaObjectType))

/** Creates a key with your own [type]. */
public fun <T : Any> Plugin.dataKey(
    name: String,
    type: PersistentDataType<*, T>,
): DataKey<T> = DataKey(NamespacedKey(this, name), type)

/** The saved value, or `null` if there is none. */
public operator fun <T : Any> PersistentDataViewHolder.get(key: DataKey<T>): T? = persistentDataContainer.get(key.key, key.type)

/** Whether there is a value for [key]. */
public operator fun PersistentDataViewHolder.contains(key: DataKey<*>): Boolean = persistentDataContainer.has(key.key, key.type)

/** Saves [value], `null` removes it. Block entities need an `update()` afterwards. */
public operator fun <T : Any> PersistentDataHolder.set(
    key: DataKey<T>,
    value: T?,
) {
    if (value == null) persistentDataContainer.remove(key.key) else persistentDataContainer.set(key.key, key.type, value)
}

/** Saves [value] in the item, `null` removes it. */
public operator fun <T : Any> ItemStack.set(
    key: DataKey<T>,
    value: T?,
) {
    editPersistentDataContainer {
        if (value == null) it.remove(key.key) else it.set(key.key, key.type, value)
    }
}

@PublishedApi
@Suppress("UNCHECKED_CAST")
internal fun <T : Any> dataType(type: Class<T>): PersistentDataType<*, T> =
    requireNotNull(dataTypes[type]) { "No PersistentDataType for ${type.name}, pass your own to dataKey" } as PersistentDataType<*, T>

private val dataTypes: Map<Class<*>, PersistentDataType<*, *>> =
    listOf(
        PersistentDataType.BYTE,
        PersistentDataType.SHORT,
        PersistentDataType.INTEGER,
        PersistentDataType.LONG,
        PersistentDataType.FLOAT,
        PersistentDataType.DOUBLE,
        PersistentDataType.STRING,
        PersistentDataType.BOOLEAN,
        PersistentDataType.BYTE_ARRAY,
        PersistentDataType.INTEGER_ARRAY,
        PersistentDataType.LONG_ARRAY,
        UuidDataType,
    ).associateBy { it.complexType }
