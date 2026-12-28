---
title: Scheduler
description: Delays, repeating tasks, work in the background and countdowns.
---

Minecraft runs 20 ticks per second. Paplin uses Kotlin's `Duration` for all times, so you can write `5.seconds`, `500.milliseconds` or `10.ticks`.

## Later

```kotlin
runSync(delay = 3.seconds) {
    broadcast(component("Three seconds later"))
}
```

Without a delay the code runs with the next tick. You need this to open or close an inventory inside an inventory event.

## Again and again

```kotlin
runTimer(interval = 5.minutes, delay = 1.minutes) {
    broadcast(component("Do not forget to vote!"))
}
```

`cancel()` ends the timer from the inside:

```kotlin
var left = 3
runTimer(interval = 1.seconds) {
    player.world.strikeLightningEffect(player.location)
    if (--left == 0) cancel()
}
```

All functions return a `BukkitTask`, so you can cancel it from the outside as well.

## Countdown

```kotlin
val countdown = countdown(10.seconds, onSecond = { left -> server.showTitle(component("$left")) }) {
    server.showTitle(component("Go!"))
}
```

`onSecond` is called with 10, 9, … 1, the last block when the time is up.

```kotlin
countdown.isPaused = true
countdown.left
countdown.cancel()
```

## In the background

Reading files or calling a website on the main thread freezes the server. Do it with `runAsync`, then go back:

```kotlin
runAsync {
    val motd = File(dataFolder, "motd.txt").readText()
    runSync { broadcast(component(motd)) }
}
```

:::caution
Most of the Paper API may only be used on the main thread. Go back with `runSync` before you touch players, worlds or entities. [Coroutines](/guides/coroutines/) make this easier.
:::
