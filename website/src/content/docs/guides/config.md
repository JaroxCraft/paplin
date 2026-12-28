---
title: Config
description: YAML files as Kotlin data classes.
---

## Setup

```kotlin title="build.gradle.kts"
plugins {
    kotlin("plugin.serialization") version "%KOTLIN%"
}

dependencies {
    implementation("de.jarox:paplin-config:%PAPLIN%+%MINECRAFT%")
}
```

## Describe your config

A config is a data class. The defaults are what a new server gets:

```kotlin
@Serializable
data class Settings(
    val maxPlayers: Int = 10,
    val welcome: @Contextual Component = mini("<green>Welcome!"),
    val spawn: SpawnSettings = SpawnSettings(),
)

@Serializable
data class SpawnSettings(
    val world: String = "world",
    val protectedRadius: Int = 16,
)
```

Texts of the type `@Contextual Component` are written in the [MiniMessage format](https://docs.papermc.io/adventure/minimessage/format/).

## Load it

```kotlin
val settingsFile = configFile("config.yml", Settings())
val settings by settingsFile

listen<PlayerJoinEvent> { it.player.sendMessage(settings.welcome) }
```

If the file does not exist, Paplin creates it:

```yaml title="plugins/MyPlugin/config.yml"
maxPlayers: 10
welcome: "<green>Welcome!"
spawn:
  world: "world"
  protectedRadius: 16
```

Options that are missing in the file get their default. Unknown ones are ignored, so old files still work after an update.

## Reload

```kotlin
commandTree("myplugin-reload") {
    withPermission("myplugin.reload")
    anyExecutor { sender, _ ->
        try {
            settingsFile.reload()
            sender.sendMessage(component("Reloaded"))
        } catch (exception: ConfigException) {
            sender.sendMessage(component(exception.message.orEmpty()))
        }
    }
}
```

If the file is not valid, the message names the line and the old values stay. `settings` always has the current values, but do not copy them into your own variables.

On the first load, the exception stops your plugin from starting, and the server log shows the message.

## Change it from code

```kotlin
settingsFile.update { it.copy(maxPlayers = 20) }
```

:::caution
This writes the whole file again. Comments that someone added are lost, so keep values that change often in another file.
:::
