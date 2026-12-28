---
title: Items
description: Create items with names, lore, enchantments and data components.
---

## Create an item

```kotlin
val sword = item(Material.DIAMOND_SWORD) {
    name("Excalibur") { color = NamedTextColor.GOLD }
    lore("Pulled from a stone")
    lore(mini("<gray>Sharpness is <red>not</red> a joke"))
    enchant(Enchantment.SHARPNESS, 10)
    unbreakable = true
}
player.inventory.addItem(sword)
```

- Minecraft shows custom names in italics. Paplin turns that off, unless you set `italic = true`.
- Each `lore` adds a line.
- `enchant` allows levels above the normal limit.

## Change an item

`edit` changes the item itself and keeps everything you do not mention:

```kotlin
player.inventory.itemInMainHand.edit {
    lore("Blessed by ${player.name}")
    glowing = true
}
```

`name = null` removes the name, `clearLore()` all lines.

## Everything else

Minecraft stores the properties of items as [data components](https://docs.papermc.io/paper/dev/data-component-api/). `component` sets any of them, `hide` removes its text from the tooltip:

```kotlin
item(Material.GOLDEN_APPLE) {
    maxStackSize = 1
    component(DataComponentTypes.RARITY, ItemRarity.EPIC)
    hide(DataComponentTypes.ATTRIBUTE_MODIFIERS)
}
```

## Recognize your item

A name is not a safe way to recognize an item, as players can rename things. Save a value in it instead, see [Persistent data](/guides/persistent-data/):

```kotlin
val wand = dataKey<Boolean>("wand")

val stick = item(Material.STICK) {
    name("Magic wand")
    data(wand, true)
}

listen<PlayerInteractEvent> {
    if (it.item?.get(wand) == true) it.player.world.strikeLightningEffect(it.player.location)
}
```
