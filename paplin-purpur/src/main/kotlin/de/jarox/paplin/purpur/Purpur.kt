package de.jarox.paplin.purpur

import io.papermc.paper.ServerBuildInfo
import net.kyori.adventure.key.Key

/** Whether the server runs Purpur or a fork of it. Everything in this package works on Paper too, see its functions. */
public val isPurpur: Boolean by lazy {
    ServerBuildInfo.buildInfo().isBrandCompatible(Key.key("purpurmc", "purpur"))
}
