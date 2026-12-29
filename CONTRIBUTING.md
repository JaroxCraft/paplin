# Contributing to Paplin

## Prerequisites

- Java 25+ (the Gradle toolchain downloads it automatically if missing)
- Git

## First-time setup

```bash
git clone https://github.com/JaroxCraft/paplin
cd paplin
./gradlew build       # sanity check — should pass
```

Install the ktlint pre-commit hook so formatting is caught before CI:

```bash
./gradlew addKtlintCheckGitPreCommitHook
```

This adds a hook that runs `ktlintCheck` on staged `.kt` files before every commit. If it fails, run `./gradlew ktlintFormat`, stage the changes, and commit again.

## Day-to-day development

```bash
./gradlew build               # compile + check
./gradlew ktlintFormat        # auto-format (run before committing)
./gradlew ktlintCheck         # check-only (what the hook runs)
./gradlew check               # formatting, compile and unit tests
./gradlew serverTest          # tests on Paper and Purpur, on every supported Minecraft version
./gradlew paperTest           # only the newest one, also purpurTest, paper26.2Test, ...
```

## Branches, commits and pull requests

`master` only changes through pull requests, merged with squash. The `conventions` check enforces the names below.

**Commits and pull request titles** follow [Conventional Commits](https://www.conventionalcommits.org). The squash commit takes the title of the pull request, and release-please takes the next version and the changelog from these titles, so describe the change for someone using the library:

```text
<type>(<scope>): <what changes, in English, lower case, no period>
```

**Branches** use the same types, with a short description in kebab-case:

```text
<type>/<short-description>
```

| Type | For | Example branch | Example title |
|---|---|---|---|
| `feat` | New API, new Minecraft versions | `feat/title-helpers` | `feat(chat): add title helpers` |
| `fix` | Bug fixes | `fix/listener-leak` | `fix(event): unregister listeners on disable` |
| `perf` | Faster, same behavior | `perf/component-builder` | `perf(chat): allocate fewer components` |
| `refactor` | Restructured, same behavior | `refactor/scheduler` | `refactor(scheduler): share the task builder` |
| `docs` | Documentation, website, README | `docs/command-guide` | `docs: explain subcommands` |
| `test` | Only tests | `test/item-dsl` | `test(item): cover enchantments` |
| `build` | Gradle and build tools | `build/gradle-10` | `build: update to Gradle 10` |
| `ci` | GitHub Actions | `ci/cache-gradle` | `ci: cache Gradle` |
| `chore` | The rest | `chore/issue-forms` | `chore: shorten the issue forms` |

`revert` and `style` are allowed too.

- The scope is optional and names the package or module in lower case, e.g. `chat`, `event`, `scheduler`.
- A `!` after the type or scope (`feat(event)!: …`) marks a breaking change.
- One concern per pull request. Fill in the template: what changes, how you verified it, what could break.
- Code, comments, commits and documentation are in English.

## Tests

New API comes with a test, in one of two places:

- `<module>/src/test` for logic that needs no server, written with [Kotest](https://kotest.io).
- `test-plugin/` for everything that needs one. `./gradlew serverTest` starts Paper and Purpur servers with this plugin, one for each supported Minecraft version, runs its tests on the main thread and stops them again. It accepts the [Minecraft EULA](https://aka.ms/MinecraftEULA) for these servers.

## Website and guides

The guides on [paplin.jarox.dev](https://paplin.jarox.dev) are Markdown files in `website/src/content/docs/`, built with [Starlight](https://starlight.astro.build). With [Bun](https://bun.sh):

```bash
cd website
bun install
bun run dev      # live reload
bun run build    # build and check internal links
```

- New API comes with a section in a guide. Compile the examples before you commit them.
- Write `%PAPLIN%`, `%MINECRAFT%`, `%KOTLIN%`, `%COMMANDAPI%` or `%PAPERWEIGHT%` in code blocks instead of a version. The build fills them in from `gradle.properties` and `gradle/libs.versions.toml`.
- Cloudflare builds and publishes every push to `master`. The API reference is built from the KDoc and published on GitHub Pages with each release, `/api/` leads there.

## Testing downstream in the example project

To try your changes in a real plugin:

1. Publish to local Maven:
   ```bash
   ./gradlew publishToMavenLocal
   # publishes de.jarox:paplin:{paplinVersion}+{minecraftVersion} to ~/.m2
   ```

2. Set the `paplin` version in the example project's `gradle/libs.versions.toml`, then build and run it with your local build:
   ```bash
   ./gradlew runServer -PuseMavenLocal=true
   ```

## How versioning works

Every module is published with the same version: `de.jarox:<module>:{paplinVersion}+{minecraftVersion}`

- `paplinVersion` in `gradle.properties` follows [SemVer](https://semver.org) and is new in every release. [release-please](https://github.com/googleapis/release-please) sets it, never change it by hand.
- `minecraft` in `gradle/libs.versions.toml` is the version Paplin compiles against. The same JAR runs on older ones too, down to the first entry of `olderMinecraftVersions` in `test-plugin/build.gradle.kts`.

The titles of the merged pull requests decide the next version:

| Title | Next version after `2.0.1+26.4.1` |
|---|---|
| `fix: …`, `perf: …` | `2.0.2+26.4.1` |
| `feat: …` | `2.1.0+26.4.1` |
| `feat: support Minecraft 26.5` | `2.1.0+26.5` |
| `feat!: …` | `3.0.0+26.4.1` |
| Everything else, or only `website/` and `test-plugin/` | No release |

During a beta, each of them only counts up `beta.1`, `beta.2` and so on.

## Release process

1. Merge pull requests to `master`. release-please opens a pull request `chore: release …` with the next version and the changelog, and keeps it up to date.
2. Open that pull request, click **Approve workflows to run** and merge it once the checks are green. GitHub asks for this click because a bot opened the pull request. The `Release` workflow creates the tag `v2.0.1` and a draft release, runs all tests, publishes to Repsy and the API reference, then publishes the release.
3. Renovate updates the example project.

Never push tags by hand. Tags have no Minecraft version, because release-please cannot read them otherwise. The title of the release names it.

**Beta:** `prerelease` in `release-please-config.json` is `true` as long as a dependency such as CommandAPI is not final. Set it to `false` in the pull request that updates the dependency (`feat: …` or `fix: …`), then the next release is stable.

## Supporting a new Minecraft version

1. In `gradle/libs.versions.toml`, update `minecraft`, `paper` and `purpur`, and `commandapi` if the current one does not support the new version.
2. Add the previous version to `olderMinecraftVersions` in `test-plugin/build.gradle.kts`.
3. Run `./gradlew check serverTest` and fix what broke, without API that is missing in older versions.
4. Update the supported versions in the README and in `website/src/content/docs/getting-started.md`.
5. Open the pull request as `feat: support Minecraft 26.5` and merge the release pull request soon after, because the website shows the new version right away.

If an old version cannot be supported any longer, remove it from the list in a `feat` pull request that says so. If it needs a fix later, create a branch such as `2.1.x` from its last tag, cherry-pick the fix, and let `release.yml` run for that branch with it as `target-branch`.

## `@NMS` policy

Any code that calls Paper NMS internals must be annotated `@OptIn(NMS::class)` at the call site. Note this in the PR description — NMS usage is fragile across MC versions and needs explicit visibility.

## If a release goes wrong

- **The workflow fails before Repsy:** nothing is public, the release is still a draft. Rerun the failed job. If the code is the problem, merge a `fix: …` and release the next version.
- **The published version is broken:** merge a `fix: …` and release the next version. Mention the problem in the notes of the broken release. Never publish the same version twice.
