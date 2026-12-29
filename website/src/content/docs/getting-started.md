---
title: Getting started
description: Set up a Paper plugin with Paplin and run it on a test server.
---

You need Java 25 and an editor, preferably [IntelliJ IDEA](https://www.jetbrains.com/idea/).

## Use the template

The quickest way is the [example project](https://github.com/new?template_name=paplin-example-project&template_owner=JaroxCraft). Create a repository from it, then start a test server with your plugin:

```sh
./gradlew runServer
```

Join `localhost` in Minecraft and run `/mycommand`.

## Add Paplin to a project

### 1. Repositories and dependencies

```kotlin title="build.gradle.kts"
plugins {
    kotlin("jvm") version "%KOTLIN%"
    id("com.gradleup.shadow") version "9.6.1"
    id("io.papermc.paperweight.userdev") version "%PAPERWEIGHT%"
    id("xyz.jpenilla.run-paper") version "3.2.0"
    id("de.eldoria.plugin-yml.paper") version "0.9.0"
}

version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.repsy.io/mvn/jaroxcraft/paplin")
    // For CommandAPI, until its version for Minecraft 26.4 is final
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}

dependencies {
    paperweight.paperDevBundle("%MINECRAFT%.build.+")

    implementation("de.jarox:paplin:%PAPLIN%+%MINECRAFT%")
    implementation("dev.jorel:commandapi-paper-shade:%COMMANDAPI%")
}

kotlin {
    jvmToolchain(25)
}

tasks.runServer {
    minecraftVersion("%MINECRAFT%")
}
```

The part after the `+` is the Minecraft version Paplin was built with. The same file runs on Minecraft 26.1.2 to 26.4.1.

For an older server, keep the Paplin version and put your Minecraft version into `paperDevBundle`, `minecraftVersion` and `apiVersion` below.

:::caution
Paplin has to be inside your plugin JAR. Install the file from `./gradlew shadowJar`, which ends in `-all.jar`, not the one from `./gradlew jar`.
:::

### 2. Main class

`PaplinPlugin` replaces `JavaPlugin`. It has `load`, `enable` and `disable` instead of `onLoad`, `onEnable` and `onDisable`, because it also starts and stops the command system.

```kotlin title="src/main/kotlin/com/example/MyPlugin.kt"
package com.example

import de.jarox.paplin.PaplinPlugin
import de.jarox.paplin.chat.component
import de.jarox.paplin.event.listen
import org.bukkit.event.player.PlayerJoinEvent

class MyPlugin : PaplinPlugin() {
    override fun enable() {
        listen<PlayerJoinEvent> {
            it.player.sendMessage(component("Welcome, ${it.player.name}!"))
        }
    }
}
```

### 3. Plugin description

```kotlin title="build.gradle.kts"
paper {
    main = "com.example.MyPlugin"
    apiVersion = "%MINECRAFT%"
}
```

The [plugin-yml](https://github.com/eldoriarpg/plugin-yml) Gradle plugin turns this into the `paper-plugin.yml` in your JAR, so do not create that file yourself. Name and version come from your Gradle project.

### 4. Run it

```sh
./gradlew runServer
```

The first start downloads Paper and stops, because you have to accept the [Minecraft EULA](https://aka.ms/MinecraftEULA) in `run/eula.txt`. Start it again afterwards.

## Optional modules

```kotlin title="build.gradle.kts"
dependencies {
    implementation("de.jarox:paplin-coroutines:%PAPLIN%+%MINECRAFT%")
    implementation("de.jarox:paplin-config:%PAPLIN%+%MINECRAFT%")
    implementation("de.jarox:paplin-purpur:%PAPLIN%+%MINECRAFT%")
}
```

`paplin-config` also needs the [serialization plugin](/guides/config/#setup).
