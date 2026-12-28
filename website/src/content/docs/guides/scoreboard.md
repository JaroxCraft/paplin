---
title: Scoreboard
description: Sidebars and teams.
---

## Sidebar

The list at the right side of the screen, with up to 15 lines:

```kotlin
val sidebar = sidebar(
    component("Manhunt") { color = NamedTextColor.GOLD },
    component("Hunters: 3"),
    component("Time: 0"),
)
sidebar.show(player)
```

Change one line or all of them. Only lines that differ are sent, so nothing flickers.

```kotlin
var seconds = 0
runTimer(interval = 1.seconds) { sidebar[1] = component("Time: ${++seconds}") }

sidebar.lines = listOf(component("Game over"))
sidebar.hide(player)
```

Everyone who sees the same sidebar sees the same lines. For personal values, create one per player and drop it when the player leaves.

## Teams

Teams color names, add a prefix and control friendly fire:

```kotlin
val hunters = mainScoreboard.team("hunters") {
    color(NamedTextColor.RED)
    prefix(component("Hunter "))
    setAllowFriendlyFire(false)
}
hunters.addPlayer(player)
```

`team` creates the team or returns the existing one. The server saves the `mainScoreboard`, so remove teams you no longer need with `hunters.unregister()`.

## Both together

A player sees one scoreboard at a time, and a sidebar has its own. Teams of the main scoreboard are not visible next to it. You have two options:

- **The same sidebar for everyone:** put it on the main scoreboard.

  ```kotlin
  sidebar(component("Manhunt"), component("Round 1"), scoreboard = mainScoreboard)
  ```

- **Different sidebars:** create the teams on the scoreboard of each sidebar with `sidebar.scoreboard.team("hunters") { }`.
