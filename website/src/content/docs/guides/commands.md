---
title: Commands
description: Commands with arguments, subcommands, permissions and suggestions.
---

Paplin uses the Kotlin DSL of the [CommandAPI](https://docs.commandapi.dev). `PaplinPlugin` starts and stops it, so you can register commands in `enable()` right away. They do not belong in `paper-plugin.yml`.

## A simple command

```kotlin
commandTree("spawn") {
    playerExecutor { player, _ ->
        player.teleport(player.world.spawnLocation)
    }
}
```

`playerExecutor` only accepts players. Use `anyExecutor` if the console may run the command too.

## Arguments

Arguments are nested. Minecraft checks them while the player is typing, so your code only sees valid values.

```kotlin
commandTree("give-coins") {
    withPermission("myplugin.coins")
    entitySelectorArgumentOnePlayer("target") {
        integerArgument("amount", min = 1) {
            anyExecutor { sender, args ->
                val target = args["target"] as Player
                val amount = args["amount"] as Int
                sender.sendMessage(component("Gave $amount coins to ${target.name}"))
            }
        }
    }
}
```

Players without the permission do not see the command.

## Subcommands

A `literalArgument` is a fixed word:

```kotlin
commandTree("game") {
    literalArgument("start") {
        anyExecutor { _, _ -> broadcast(component("The game starts!")) }
    }
    literalArgument("stop") {
        anyExecutor { _, _ -> broadcast(component("The game is over.")) }
    }
}
```

## More

The [CommandAPI documentation](https://docs.commandapi.dev) lists all arguments and explains suggestions, optional arguments and requirements.
