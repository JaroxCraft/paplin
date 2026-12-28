---
title: Purpur
description: Use Purpur features in a plugin that still runs on Paper.
---

[Purpur](https://purpurmc.org) is a server based on Paper with more features. Plugins with Paplin run on both, and every version is tested on both.

## Setup

```kotlin title="build.gradle.kts"
dependencies {
    implementation("de.jarox:paplin-purpur:%PAPLIN%+%MINECRAFT%")
}
```

Your plugin still compiles against Paper. On a Paper server these functions do nothing, so you need no second version of your plugin.

## Players

```kotlin
onAfkChange { player, isAfk ->
    broadcast(component(if (isAfk) "${player.name} is away" else "${player.name} is back"))
}

player.highlightBlock(player.location, duration = 10.seconds, text = "Here!")
player.clearHighlights()
```

`player.isAfk` reads and changes the state. On Paper it is always `false`.

## Entities

```kotlin
val zombie = player.world.spawn(player.location, Zombie::class.java)
zombie.burnInDaylight(false)
zombie.fireImmune(true)
```

Purpur can make every mob ridable, see `ridable` in `purpur.yml`:

```kotlin
onRidableJump { entity -> entity.velocity = entity.velocity.setY(1.0) }
```

`entity.canBeRidden` tells you whether that is the case.

## Your own checks

```kotlin
if (!isPurpur) logger.info("AFK messages need Purpur")
```

:::note
To use other parts of the Purpur API, for example its events with `listen`, your plugin has to compile against Purpur. Check `isPurpur` before you call them.
:::
