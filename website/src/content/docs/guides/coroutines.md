---
title: Coroutines
description: Wait for time, background work and events without callbacks.
---

## Setup

```kotlin title="build.gradle.kts"
dependencies {
    implementation("de.jarox:paplin-coroutines:%PAPLIN%+%MINECRAFT%")
}
```

## Launch

```kotlin
launch {
    player.sendMessage(component("Ready?"))
    delay(2.seconds)
    player.sendMessage(component("Go!"))
}
```

The code runs on the main thread, so you can use the whole Paper API. `delay` does not block the server.

When the plugin is disabled, its coroutines are cancelled. An exception is logged and does not affect the others.

## Work in the background

```kotlin
launch {
    val text = withContext(Dispatchers.IO) { File(dataFolder, "rules.txt").readText() }
    // Back on the main thread
    player.sendMessage(mini(text))
}
```

To reach the main thread from somewhere else, use `withContext(mainThread) { }`.

## Wait for an event

`awaitEvent` pauses until the next matching event:

```kotlin
launch {
    player.sendMessage(component("Click a block within 30 seconds"))
    val click = withTimeoutOrNull(30.seconds) {
        awaitEvent<PlayerInteractEvent> { it.player == player && it.clickedBlock != null }
    }
    if (click == null) {
        player.sendMessage(component("Too slow!"))
    } else {
        click.isCancelled = true
        player.sendMessage(component("You chose ${click.clickedBlock?.type}"))
    }
}
```

The coroutine continues inside the event, so you can still cancel it. After a `delay` or other waiting it is too late for that.

:::tip
Players can leave while a coroutine waits. Check `player.isOnline` before you go on after a longer time.
:::
