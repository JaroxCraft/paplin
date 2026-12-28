---
title: Events
description: React to events with one function and stop when you want.
---

## Listen

```kotlin
listen<BlockBreakEvent> {
    it.player.sendMessage(component("You broke ${it.block.type}"))
}
```

`listen` belongs to the plugin, so it works anywhere in your main class. In other classes, call it on the plugin: `plugin.listen<BlockBreakEvent> { }`. When the plugin is disabled, all listeners are removed.

## Priority and cancelled events

```kotlin
listen<BlockBreakEvent>(priority = EventPriority.HIGH, ignoreCancelled = true) {
    if (it.block.type == Material.SPAWNER) it.isCancelled = true
}
```

- `priority` decides the order. `LOWEST` runs first, `MONITOR` last. Do not change the event in `MONITOR`.
- With `ignoreCancelled = true`, events that another plugin has cancelled are skipped.

## Stop listening

`listen` returns the listener:

```kotlin
val listener = listen<PlayerMoveEvent> { it.isCancelled = true }
runSync(delay = 10.seconds) { listener.unregister() }
```

A listener can also remove itself, for something that happens once:

```kotlin
listen<PlayerDeathEvent> {
    broadcast(component("First death: ${it.player.name}"))
    unregister()
}
```

With [coroutines](/guides/coroutines/#wait-for-an-event) you can wait for an event in the middle of a function.
