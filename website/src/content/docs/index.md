---
title: Kotlin for Paper plugins
description: Kotlin for Minecraft Paper plugins, with commands, events, items, menus and more in a few lines.
sidebar:
  label: Overview
---

Paplin is a Kotlin library for [Paper](https://papermc.io) plugins. It wraps the parts of the Paper API you use all the time, so they read like Kotlin. Everything runs on Paper and [Purpur](https://purpurmc.org).

```kotlin
class MyPlugin : PaplinPlugin() {
    override fun enable() {
        commandTree("heal") {
            playerExecutor { player, _ ->
                player.health = 20.0
                player.sendMessage(mini("<green>You feel better."))
            }
        }

        listen<PlayerJoinEvent> {
            val player = it.player
            runSync(delay = 1.seconds) { player.showTitle(component("Welcome!")) }
        }
    }
}
```

## Start here

- [Getting started](/getting-started/): from an empty folder to a plugin on a test server.
- [Migrating from 1.x](/migration/): what changed in 2.0.

## What is inside

| Guide | What you get |
| --- | --- |
| [Commands](/guides/commands/) | Commands with arguments, subcommands and permissions |
| [Events](/guides/events/) | `listen<PlayerJoinEvent> { }` |
| [Scheduler](/guides/scheduler/) | Delays, timers and countdowns with `5.seconds` or `20.ticks` |
| [Chat](/guides/chat/) | Components, MiniMessage, titles, sounds, boss bars |
| [Items](/guides/items/) | Names, lore, enchantments and data components |
| [Menus](/guides/menus/) | Chest menus with buttons |
| [Scoreboard](/guides/scoreboard/) | Sidebars and teams |
| [Persistent data](/guides/persistent-data/) | Typed values that Minecraft saves for you |
| [Coroutines](/guides/coroutines/) | Waiting without callbacks |
| [Config](/guides/config/) | YAML files as data classes |
| [Purpur](/guides/purpur/) | Purpur features in plugins that still run on Paper |

## Modules

Take only what you need. All modules have the same version.

| Artifact | Adds |
| --- | --- |
| `de.jarox:paplin` | Everything except the three below |
| `de.jarox:paplin-coroutines` | Coroutines, with kotlinx.coroutines |
| `de.jarox:paplin-config` | Typed configs, with kotlinx.serialization |
| `de.jarox:paplin-purpur` | Purpur features |

Every function is described in the [API reference](/api/).
