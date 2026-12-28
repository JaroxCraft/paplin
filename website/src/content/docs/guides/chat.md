---
title: Chat
description: Styled text, MiniMessage, titles, sounds and boss bars.
---

## Components

Minecraft text is made of components: pieces with their own color, style and actions.

```kotlin
player.sendMessage(
    component("Hello ") {
        color = NamedTextColor.GRAY
        text(player.name) {
            color = NamedTextColor.GOLD
            bold = true
        }
        text("!")
    },
)
```

Inner texts inherit the style of the outer one. Any color works with `TextColor.color(0x3ECF6E)`.

## MiniMessage

For longer texts, or texts from a config, the [MiniMessage format](https://docs.papermc.io/adventure/minimessage/format/) is shorter:

```kotlin
player.sendMessage(mini("<gray>Hello <gold><bold><name></bold></gold>!", "name" to player.name))
player.sendMessage(mini("<rainbow>What a day</rainbow>"))
```

:::caution
Pass everything that comes from players as a placeholder, like `name` above. Inside the text itself, a player could add their own tags, for example a click that runs a command.
:::

## Hover and click

```kotlin
player.sendMessage(
    component("[Go home]") {
        color = NamedTextColor.GREEN
        hover("Teleports you to your bed")
        runCommand("/home")
    },
)
```

There are also `suggestCommand`, `openUrl` and `copyToClipboard`.

## Titles and action bar

```kotlin
player.showTitle(component("Round 2"), subtitle = component("Fight!"), stay = 2.seconds)
player.sendActionBar(component("12 coins"))
```

## Sounds

```kotlin
player.playSound(Sound.ENTITY_PLAYER_LEVELUP, pitch = 1.5f)
```

## Boss bar

```kotlin
val bar = bossBar(component("Dragon"), color = BossBar.Color.PURPLE)
player.showBossBar(bar)

bar.progress(0.5f)
player.hideBossBar(bar)
```

## Everyone at once

Titles, sounds, messages and boss bars work for a player, a `World` and the whole `server`:

```kotlin
broadcast(component("Restart in 5 minutes"))
server.showTitle(component("Restart!"))
player.world.playSound(Sound.ENTITY_ENDER_DRAGON_GROWL)
```
