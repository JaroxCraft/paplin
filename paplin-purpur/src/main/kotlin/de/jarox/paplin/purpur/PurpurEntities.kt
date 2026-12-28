package de.jarox.paplin.purpur

import de.jarox.paplin.event.listen
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.Listener
import org.bukkit.plugin.Plugin
import org.purpurmc.purpur.event.entity.RidableSpacebarEvent

/** Whether players can ride this entity, as set in `purpur.yml`. On Paper always `false`. */
public val Entity.canBeRidden: Boolean get() = isPurpur && isRidable

/** Makes the entity immune to fire or not, `null` restores the default of its type. Does nothing on Paper. */
public fun Entity.fireImmune(immune: Boolean?) {
    if (isPurpur) setImmuneToFire(immune)
}

/** Whether the entity burns in sunlight. Does nothing on Paper. */
public fun LivingEntity.burnInDaylight(burn: Boolean) {
    if (isPurpur) setShouldBurnInDay(burn)
}

/**
 * Calls [handler] when a player presses the jump key while riding an entity.
 *
 * @return the listener, or `null` on Paper, where only vanilla mounts can be ridden
 */
public fun Plugin.onRidableJump(handler: (entity: Entity) -> Unit): Listener? {
    if (!isPurpur) return null
    return listen<RidableSpacebarEvent>(ignoreCancelled = true) { handler(it.entity) }
}
