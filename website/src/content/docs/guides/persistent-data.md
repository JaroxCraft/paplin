---
title: Persistent data
description: Save typed values with players, items, entities, chunks and worlds.
---

Minecraft can save your values together with a player, an item, an entity, a chunk or a world. You need no file and no database.

## Save and read

```kotlin
val coins = dataKey<Int>("coins")

player[coins] = 100
val balance = player[coins] ?: 0
```

A value that was never set is `null`. Setting `null` removes it:

```kotlin
player[coins] = null
if (coins in player) player.sendMessage(component("You have coins"))
```

Create each key once, for example as a property of your plugin class with `by lazy { dataKey<Int>("coins") }`.

## Items

It works the same with items:

```kotlin
val owner = dataKey<UUID>("owner")
val item = player.inventory.itemInMainHand
item[owner] = player.uniqueId
```

## Types

| Kind | Types |
| --- | --- |
| Numbers | `Byte`, `Short`, `Int`, `Long`, `Float`, `Double` |
| Other | `String`, `Boolean`, `UUID` |
| Arrays | `ByteArray`, `IntArray`, `LongArray` |

For anything else, pass your own [`PersistentDataType`](https://docs.papermc.io/paper/dev/pdc/): `dataKey("home", LocationDataType)`.

:::note
Values belong to your plugin and the name of the key. If you rename a key, the old values stay, but you no longer find them. For players who are offline, use a database.
:::
