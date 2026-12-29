# ![Paplin — Kotlin for Minecraft Paper plugins](.github/banner.png)

<p align="center">
  <a href="https://github.com/JaroxCraft/paplin/releases/latest"><img src="https://img.shields.io/github/v/release/JaroxCraft/paplin?label=release&amp;logo=github&amp;style=plastic&amp;labelColor=171717&amp;logoColor=white&amp;color=1D9A4A" alt="Latest release"></a>
  <a href="https://github.com/JaroxCraft/paplin/actions/workflows/ci.yml?query=branch%3Amaster"><img src="https://img.shields.io/github/actions/workflow/status/JaroxCraft/paplin/ci.yml?branch=master&amp;label=build&amp;logo=githubactions&amp;style=plastic&amp;labelColor=171717&amp;logoColor=white" alt="Build status on master"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/JaroxCraft/paplin?style=plastic&amp;labelColor=171717&amp;color=1D9A4A" alt="MIT License"></a>
  <br>
  <a href="https://papermc.io"><img src="https://img.shields.io/badge/Minecraft-26.1.2%20to%2026.4.1-1D9A4A?style=plastic&amp;labelColor=171717" alt="Minecraft 26.1.2 to 26.4.1"></a>
  <a href="https://paplin.jarox.dev/guides/purpur/"><img src="https://img.shields.io/badge/Runs%20on-Paper%20%26%20Purpur-1D9A4A?style=plastic&amp;labelColor=171717" alt="Runs on Paper and Purpur"></a>
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-2.5-1D9A4A?logo=kotlin&amp;style=plastic&amp;labelColor=171717&amp;logoColor=white" alt="Kotlin 2.5"></a>
</p>

<p align="center">
  <strong>Write Paper plugins that read like Kotlin.</strong><br>
  Commands, events, items, menus, scoreboards and more, each in a few lines.
</p>

<p align="center">
  <a href="https://paplin.jarox.dev/getting-started/">Getting started</a> ·
  <a href="https://paplin.jarox.dev">Guides</a> ·
  <a href="https://jaroxcraft.github.io/paplin/">API reference</a> ·
  <a href="https://paplin.jarox.dev/migration/">Migrating from 1.x</a>
</p>

## What it looks like

```kotlin
class MyPlugin : PaplinPlugin() {
    override fun enable() {
        val warps = gui(component("Warps"), rows = 3) {
            button(row = 2, column = 5, item(Material.GRASS_BLOCK) { name("Spawn") }) {
                player.teleport(player.world.spawnLocation)
                player.closeInventory()
            }
        }

        commandTree("warps") {
            playerExecutor { player, _ -> warps.open(player) }
        }

        listen<PlayerJoinEvent> {
            val player = it.player
            runSync(delay = 1.seconds) {
                player.showTitle(mini("<green>Welcome, <name>!", "name" to player.name))
            }
        }
    }
}
```

## Quick start

Create a plugin from the [template](https://github.com/new?template_name=paplin-example-project&template_owner=JaroxCraft) and run `./gradlew runServer`.

Or add Paplin to your project. You find the latest version under [Releases](https://github.com/JaroxCraft/paplin/releases), and the complete setup under [Getting started](https://paplin.jarox.dev/getting-started/).

```kotlin
repositories {
    maven("https://repo.repsy.io/mvn/jaroxcraft/paplin")
}

dependencies {
    implementation("de.jarox:paplin:<version>")
}
```

The part after the `+` is the Minecraft version Paplin was built with, for example `2.0.0-beta.1+26.4.1`. It also runs on older ones:

| Paplin | Minecraft |
| --- | --- |
| 2.0 | 26.1.2 to 26.4.1 |
| 1.2.1 | 26.2 |

## Modules

| Artifact | What you get |
| --- | --- |
| `paplin` | [Commands](https://paplin.jarox.dev/guides/commands/), [events](https://paplin.jarox.dev/guides/events/), [scheduler](https://paplin.jarox.dev/guides/scheduler/), [chat](https://paplin.jarox.dev/guides/chat/), [items](https://paplin.jarox.dev/guides/items/), [menus](https://paplin.jarox.dev/guides/menus/), [scoreboard](https://paplin.jarox.dev/guides/scoreboard/), [persistent data](https://paplin.jarox.dev/guides/persistent-data/) |
| `paplin-coroutines` | [Coroutines](https://paplin.jarox.dev/guides/coroutines/) on the main thread that end with your plugin |
| `paplin-config` | [YAML configs](https://paplin.jarox.dev/guides/config/) as data classes |
| `paplin-purpur` | [Purpur features](https://paplin.jarox.dev/guides/purpur/) in plugins that still run on Paper |

Every change is tested on real Paper and Purpur servers, on every supported Minecraft version.

## Contributing

Bug reports and pull requests are welcome. [CONTRIBUTING.md](CONTRIBUTING.md) explains the setup, the tests and the naming of branches and commits.

## License

Paplin is licensed under the [MIT License](LICENSE).
