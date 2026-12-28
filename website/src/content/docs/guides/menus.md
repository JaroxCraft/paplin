---
title: Menus
description: Chest menus with buttons, several pages and live updates.
---

## A menu with buttons

```kotlin
val menu = gui(component("Warps"), rows = 3) {
    button(row = 2, column = 4, item(Material.GRASS_BLOCK) { name("Spawn") }) {
        player.teleport(player.world.spawnLocation)
        player.closeInventory()
    }
    button(row = 2, column = 6, item(Material.BARRIER) { name("Close") }) {
        player.closeInventory()
    }
    fill(item(Material.GRAY_STAINED_GLASS_PANE) { name(" ") })
}
menu.open(player)
```

Rows and columns start at 1 in the top left corner. A menu has 1 to 6 rows with 9 columns. Call `fill` last, it only uses empty slots.

Players cannot take or add items. While a menu is open, their own inventory is locked too.

Inside a button you have:

| Name | Meaning |
| --- | --- |
| `player` | Who clicked |
| `type` | How, for example `ClickType.RIGHT` or `ClickType.SHIFT_LEFT` |
| `gui` | The menu, to change it |

## Change it while it is open

```kotlin
var votes = 0
gui(component("Vote"), rows = 1) {
    button(row = 1, column = 5, item(Material.LIME_DYE) { name("Votes: 0") }) {
        votes++
        gui.item(row = 1, column = 9, item(Material.PAPER) { name("Votes: $votes") })
    }
}.open(player)
```

Everyone who opened the same menu sees the change. For personal content, create a menu per player.

## Several pages

Clear the menu and build it again with other content:

```kotlin
fun Gui.showPage(materials: List<Material>, page: Int) {
    clear()
    materials.drop(page * 45).take(45).forEachIndexed { index, material ->
        item(row = index / 9 + 1, column = index % 9 + 1, item(material))
    }
    if (page > 0) {
        button(row = 6, column = 1, item(Material.ARROW) { name("Back") }) { gui.showPage(materials, page - 1) }
    }
    if (materials.size > (page + 1) * 45) {
        button(row = 6, column = 9, item(Material.ARROW) { name("Next") }) { gui.showPage(materials, page + 1) }
    }
}
```

```kotlin
val blocks = Material.entries.filter { it.isItem && it.isBlock }
gui(component("Blocks"), rows = 6) { showPage(blocks, page = 0) }.open(player)
```

## When it closes

```kotlin
gui(component("Kit"), rows = 1) {
    onClose { it.sendMessage(component("Good luck!")) }
}
```

This also runs when the player leaves the server or opens something else.
