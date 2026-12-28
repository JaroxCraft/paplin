package de.jarox.paplin.data

import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataType
import java.util.UUID

/** Saves a [UUID] as its two halves. */
internal object UuidDataType : PersistentDataType<LongArray, UUID> {
    override fun getPrimitiveType(): Class<LongArray> = LongArray::class.java

    override fun getComplexType(): Class<UUID> = UUID::class.java

    override fun toPrimitive(
        complex: UUID,
        context: PersistentDataAdapterContext,
    ): LongArray = longArrayOf(complex.mostSignificantBits, complex.leastSignificantBits)

    override fun fromPrimitive(
        primitive: LongArray,
        context: PersistentDataAdapterContext,
    ): UUID = UUID(primitive[0], primitive[1])
}
