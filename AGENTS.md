# AGENTS.md

## What this is

Kotlin library wrapping Paper Minecraft server API with idiomatic Kotlin DSLs. Published to Repsy Maven. No application entrypoint — consumed by downstream plugin projects.

## Critical facts

- **Java target: 25**
- **Version format:** `$paplinVersion+$minecraftVersion` (uses `+`, SemVer build metadata). The `+` separator is intentional — Maven resolves it fine on Repsy.
- **Default branch is `master`**. CI workflows are configured for `master`.
- **Repsy is public for reads** — no auth needed to fetch artifacts.

## Commands

```bash
./gradlew check          # ktlintCheck + compile + unit tests
./gradlew serverTest     # runs test-plugin on real Paper and Purpur servers, on every supported Minecraft version
./gradlew paperTest       # only the newest version, also purpurTest, paper26.2Test, ...
./gradlew ktlintFormat   # auto-format
./gradlew ktlintCheck    # check-only
./gradlew build          # check + JARs
./gradlew publish        # requires REPSY_USER + REPSY_PASSWORD env vars
```

## Conventions

Enforced by `.github/workflows/conventions.yml`, details in `CONTRIBUTING.md`.

- **Never push to `master`.** Every change is a pull request, merged with squash.
- **Titles and commits:** Conventional Commits in English, lower case, no period: `feat(chat): add title helpers`. `!` marks a breaking change.
- **Branches:** `<type>/<kebab-case>` with the same types: `feat/title-helpers`. Never `feature/` or `bugfix/`.
- **Types:** `feat`, `fix`, `perf`, `revert`, `docs`, `refactor`, `test`, `build`, `ci`, `chore`, `style`.
- One concern per pull request, body from `.github/pull_request_template.md`.

## Releases

Tag-driven. Push a `v*` tag → `release.yml` validates tag matches versions in `gradle.properties` and `gradle/libs.versions.toml`, publishes, polls Repsy for 60s, creates GitHub Release.

**Never hardcode credentials.** They come from `REPSY_USER` / `REPSY_PASSWORD` env vars.

**The `+` character is NOT valid in GitHub Actions tag filter patterns.** Use `v*` and validate format in the script.

## Versioning

Versions are split across two files:

```properties
# gradle.properties
paplinVersion=1.0.0
```

```toml
# gradle/libs.versions.toml
[versions]
minecraft = "26.4.1"
```

| Situation | paplinVersion | minecraftVersion |
|---|---|---|
| MC update, no API change | unchanged | bump in `libs.versions.toml` |
| New DSL feature | MINOR | maybe |
| Breaking API change | MAJOR | maybe |
| Bug fix | PATCH | unchanged |
| Tooling only | unchanged | unchanged (no release) |

Pre-release tags (e.g. `v1.0.0-beta.1+26.1.2`) create GitHub Releases marked as pre-release.

## Tests

- **Unit tests** (Kotest, `<module>/src/test`): logic that needs no server.
- **Server tests** (`test-plugin/`): everything that touches Bukkit registries, events, the scheduler or commands. `test("name") { }` runs on the main thread, `wait(ticks)` lets the server tick. There is no player on this server.
- New API needs a test in one of the two.

Against a real plugin: `./gradlew publishToMavenLocal`, then build the plugin with `-PuseMavenLocal=true` (`paplin-example-project` and `levelborder-manhunt` support it).

## `@NMS` policy

Any code calling Paper NMS internals must be annotated `@OptIn(NMS::class)` at call sites. This marks version-fragile APIs.

## Architecture

|Module|Artifact|
|---|---|
|`paplin/`|`de.jarox:paplin`, the core without extra dependencies|
|`paplin-purpur/`|`de.jarox:paplin-purpur`, Purpur features that do nothing on Paper|
|`paplin-coroutines/`|`de.jarox:paplin-coroutines`, `plugin.launch { }`, `mainThread`, `awaitEvent`|
|`paplin-config/`|`de.jarox:paplin-config`, typed YAML files with kotlinx.serialization|
|`website/`|paplin.jarox.dev, Astro Starlight with Bun, deployed by Cloudflare from `master`|
|`test-plugin/`|not published, server tests|
|`buildSrc/`|`paplin.kotlin` (every module), `paplin.paper` (compiles against Paper), `paplin.library` (published modules)|

**Every module runs on Paper and Purpur, on every Minecraft version from 26.1.2 to the one in `libs.versions.toml`.** One JAR for all of them: it compiles against the newest version, `olderMinecraftVersions` in `test-plugin/build.gradle.kts` lists the others that `serverTest` covers. Never use API that is missing in an older one. All of them compile against Paper, except `paplin-purpur`, which compiles against the Purpur API. Its functions check `isPurpur` first and never expose a Purpur type, because plugins compile against Paper.

A feature gets its own `paplin-<name>` module only if it needs a new dependency. Otherwise it is a package in `paplin/`.

Core source: `paplin/src/main/kotlin/de/jarox/paplin/`

- **Plugin lifecycle:** `PaplinPlugin.kt` — abstract base extending `JavaPlugin`
- **Commands:** the Kotlin DSL of the [CommandAPI](https://docs.commandapi.dev), started and stopped by `PaplinPlugin`
- **Events:** `event/Listeners.kt` — `plugin.listen<EventType> { }`, `listener.unregister()`
- **Scheduler:** `scheduler/` — `plugin.runSync`, `runAsync`, `runTimer` with `kotlin.time.Duration`, `20.ticks`
- **Chat:** `chat/` — `component { }`, `mini("<red>…")`, and `showTitle`, `playSound`, `bossBar` for any `Audience`
- **Items:** `item/ItemBuilder.kt` — `item(Material.STICK) { }`, `stack.edit { }`, based on data components
- **Menus:** `gui/Gui.kt` — `plugin.gui(title, rows) { button(row, column, item) { } }`. Listeners only exist while a menu is open.
- **Scoreboard:** `scoreboard/` — `sidebar(title, lines)`, `mainScoreboard.team("red") { }`
- **Countdown:** `scheduler/Countdown.kt` — `plugin.countdown(10.seconds, onSecond = { }) { }`
- **Persistent data:** `data/DataKey.kt` — `plugin.dataKey<Int>("coins")`, `player[coins] = 5`
- **Extensions:** `extension/` — `server`, `onlinePlayers`, `broadcast()`
- **NMS annotation:** `annotation/NMS.kt` — opt-in for version-fragile APIs

## Config

- Version catalog: `gradle/libs.versions.toml`
- Renovate bot manages dependency updates
- Gradle config cache + parallel + caching enabled
