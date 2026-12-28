package de.jarox.paplin.annotation

/** Marks API that uses server internals and can break with any Minecraft version. */
@RequiresOptIn("This uses server internals and can break with any Minecraft version", RequiresOptIn.Level.WARNING)
@Retention(AnnotationRetention.BINARY)
public annotation class NMS
