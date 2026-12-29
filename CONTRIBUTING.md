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

**Commits and pull request titles** follow [Conventional Commits](https://www.conventionalcommits.org). The squash commit takes the title of the pull request, and the release notes list these titles, so describe the change for someone using the library:

```text
<type>(<scope>): <what changes, in English, lower case, no period>
```

**Branches** use the same types, with a short description in kebab-case:

```text
<type>/<short-description>
```

| Type | For | Example branch | Example title |
|---|---|---|---|
| `feat` | New API | `feat/title-helpers` | `feat(chat): add title helpers` |
| `fix` | Bug fixes | `fix/listener-leak` | `fix(event): unregister listeners on disable` |
| `perf` | Faster, same behavior | `perf/component-builder` | `perf(chat): allocate fewer components` |
| `refactor` | Restructured, same behavior | `refactor/scheduler` | `refactor(scheduler): share the task builder` |
| `docs` | Documentation, website, README | `docs/command-guide` | `docs: explain subcommands` |
| `test` | Only tests | `test/item-dsl` | `test(item): cover enchantments` |
| `build` | Gradle, Minecraft and other versions | `build/minecraft-26.3` | `build: update to Minecraft 26.3` |
| `ci` | GitHub Actions | `ci/cache-gradle` | `ci: cache Gradle` |
| `chore` | Releases and the rest | `chore/release-1.3.0` | `chore: release 1.3.0+26.3` |

`revert` and `style` are allowed too.

- The scope is optional and names the package or module in lower case, e.g. `chat`, `event`, `scheduler`.
- A `!` after the type or scope (`feat(event)!: …`) marks a breaking change and needs a MAJOR version.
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

| Situation | `paplinVersion` | `minecraftVersion` |
|---|---|---|
| MC update, no API change | unchanged | bump in `libs.versions.toml` |
| New DSL feature | MINOR bump | maybe |
| Breaking API change | MAJOR bump | maybe |
| Bug fix only | PATCH bump | unchanged |
| Tooling/CI only | unchanged | unchanged — no release |

## Release process

> Releases are tag-driven. The CI release workflow triggers on `v*` tags and handles publishing, verification, and GitHub Release creation automatically.

**Step-by-step:**

1. Merge all intended changes to `master`. CI must be green.

2. Decide what changed (see table above) and bump the relevant version(s):
   ```properties
   # gradle.properties
   paplinVersion=1.1.0
   ```
   ```toml
   # gradle/libs.versions.toml
   [versions]
   minecraft = "26.1.2"
   ```

3. Open a pull request from `chore/release-1.1.0` titled `chore: release 1.1.0+26.1.2` and merge it.

4. Tag the merged commit. The tag must exactly match the versions in the project files:
   ```bash
   git switch master && git pull
   git tag v1.1.0+26.1.2
   git push origin v1.1.0+26.1.2
   ```
   The release workflow validates this before doing anything. If tag ≠ project files, the workflow fails immediately with a clear error — nothing is published.

5. Watch the Actions tab. The workflow:
   - Validates tag vs `gradle.properties` and `gradle/libs.versions.toml`
   - Runs `./gradlew check`
   - Publishes to Repsy
   - Polls until the artifact appears (up to 60 seconds)
   - Creates the GitHub Release with auto-generated notes

6. Update the example project: bump `paplin` and (if applicable) `minecraft` in `gradle/libs.versions.toml`.

## Bumping the Minecraft version

1. Update `minecraft` in `gradle/libs.versions.toml`
2. Update `paperweight-userdev` in `gradle/libs.versions.toml` if a new plugin version is available
3. Fix any compilation errors from API changes
4. Run `./gradlew ktlintFormat && ./gradlew check`
5. Follow the normal release process above

## `@NMS` policy

Any code that calls Paper NMS internals must be annotated `@OptIn(NMS::class)` at the call site. Note this in the PR description — NMS usage is fragile across MC versions and needs explicit visibility.

## If a release goes wrong

If the workflow publishes a broken artifact:

1. Yank the release on GitHub (mark it as a pre-release or delete it)
2. Contact Repsy support if the artifact needs removal from the registry
3. Fix the issue on `master`
4. Delete the bad tag locally and remotely:
   ```bash
   git tag -d v1.1.0+26.1.2
   git push origin :refs/tags/v1.1.0+26.1.2
   ```
5. Re-tag after the fix is pushed
