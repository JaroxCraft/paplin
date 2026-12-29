# AGENTS.md

Paplin is a Kotlin library for Paper plugins, used by other plugin projects. The modules and guides are described in `README.md` and `website/src/content/docs/`.

## Checks

```bash
./gradlew ktlintFormat   # before every check
./gradlew check          # code style, compile, unit tests
./gradlew paperTest      # server tests on the newest Minecraft version
./gradlew serverTest     # server tests on Paper and Purpur, every supported version
```

New API needs a test and a section in a guide:

- `<module>/src/test` (Kotest) for logic that needs no server.
- `test-plugin/` for everything else. `test("name") { }` runs on the main thread, `wait(ticks)` lets the server tick. There is no player on this server.

## Design rules

- **One JAR runs on Paper and Purpur, on every supported Minecraft version.** It compiles against the newest one, so the compiler does not notice API that is missing in an older one. `serverTest` does. The older versions are listed in `test-plugin/build.gradle.kts`.
- **`paplin-purpur` is the only module that compiles against Purpur.** Its functions check `isPurpur` first and never expose a Purpur type, because plugins compile against Paper.
- **A new module only for a new dependency.** Everything else is a package in `paplin/`.
- **Code that calls server internals** is marked `@NMS`, its callers use `@OptIn(NMS::class)`.

## Names

`master` only changes through squash-merged pull requests with one concern each. CI checks the names:

- Titles and commits: `feat(chat): add title helpers`, in English, lower case, no period. `!` marks a breaking change.
- Branches: `feat/title-helpers`.
- Types for both: `feat`, `fix`, `perf`, `revert`, `docs`, `refactor`, `test`, `build`, `ci`, `chore`, `style`.

The title decides the next version: `fix` and `perf` raise the patch, `feat` the minor, `!` the major version. A new Minecraft version is a `feat`.

## Releases

release-please opens a pull request `chore: release …`, merging it publishes everything.

- It alone changes `paplinVersion`, `CHANGELOG.md`, `.release-please-manifest.json` and the tags.
- Maven versions name the Minecraft version (`2.0.1+26.4.1`), tags do not (`v2.0.1`), because release-please misreads them otherwise.
- `prerelease` in `release-please-config.json` stays `true` while CommandAPI is a snapshot.

`CONTRIBUTING.md` has the steps for a release, a new Minecraft version and testing in a real plugin.
