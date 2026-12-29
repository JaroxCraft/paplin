---
title: Migrating from 1.x
description: What changed in Paplin 2.0 and how to update your plugin.
---

Paplin 2.0 runs on Minecraft 26.1.2 to 26.4.1 and needs Kotlin 2.5. Update the versions, then go through this list. The compiler finds every place you have to change.

## Build

Until CommandAPI 12.2.0 is final, add its snapshot repository and version:

```kotlin title="build.gradle.kts"
repositories {
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}

dependencies {
    implementation("de.jarox:paplin:%PAPLIN%+%MINECRAFT%")
    implementation("dev.jorel:commandapi-paper-shade:%COMMANDAPI%")
}
```

## Events

`listen` is called on the plugin instead of taking it as a parameter.

| 1.x | 2.0 |
| --- | --- |
| `listen<E>(this) { }` | `listen<E> { }` |
| `listen<E>(plugin) { }` | `plugin.listen<E> { }` |
| `listen<E>(plugin, register = false) { }` | Call `listen` when you need it |
| `SimpleListener`, `listener.register(plugin)` | `listen`, which returns a `Listener` |

## Scheduler

Times are a `Duration`. Import `de.jarox.paplin.scheduler.ticks` or `kotlin.time.Duration.Companion.seconds`.

| 1.x | 2.0 |
| --- | --- |
| `runSync(ticks = 20) { }` | `runSync(delay = 1.seconds) { }` |
| `runTimer(20) { }` | `runTimer(interval = 20.ticks) { }` |
| `runTimer(20, 100) { }` | `runTimer(interval = 20.ticks, delay = 100.ticks) { }` |

## Components

| 1.x | 2.0 |
| --- | --- |
| `underline`, `obfuscate` | `underlined`, `obfuscated` |
| `component(other)` inside a builder | `append(other)` |
| `component(other) { }` inside a builder | `append(component(other) { })` |

`component(other) { }` now keeps the style of `other`. In 1.x it removed bold, italic and so on, unless you set them again.
