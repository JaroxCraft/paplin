import xyz.jpenilla.runpaper.task.RunServer

plugins {
    id("paplin.paper")
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
}

repositories {
    ivy("https://api.purpurmc.org/v2/purpur") {
        name = "PurpurDownloads"
        patternLayout { artifact("[revision]/[classifier]/download") }
        metadataSources { artifact() }
        content { includeModule("org.purpurmc", "purpur-server") }
    }
}

// Paplin compiles against the version in libs.versions.toml and also runs on these. Oldest first.
val olderMinecraftVersions = listOf("26.1.2", "26.2", "26.3")

dependencies {
    implementation(project(":paplin"))
    implementation(project(":paplin-purpur"))
    implementation(project(":paplin-coroutines"))
    implementation(project(":paplin-config"))
    implementation(libs.commandapi.paper.shade)
    implementation(kotlin("test"))
}

tasks.processResources {
    val properties = mapOf("version" to version, "minecraft" to olderMinecraftVersions.first())
    inputs.properties(properties)
    filesMatching("paper-plugin.yml") { expand(properties) }
}

// Gradle runs these tasks in parallel, and every server needs its own memory
abstract class TestServers : BuildService<BuildServiceParameters.None>

val testServers =
    gradle.sharedServices.registerIfAbsent("testServers", TestServers::class) {
        maxParallelUsages = 2
    }

fun registerServerTest(
    name: String,
    serverName: String,
    minecraft: String,
    configure: RunServer.() -> Unit = {},
) = tasks.register<RunServer>(name) {
    group = "verification"
    description = "Starts a $serverName $minecraft server that runs the tests in this module and stops again."

    val label = "$serverName $minecraft"
    val serverDirectory = layout.buildDirectory.dir(name)
    val report = serverDirectory.map { it.file("paplin-tests.txt") }

    usesService(testServers)
    minecraftVersion(minecraft)
    configure()
    pluginJars(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = serverDirectory
    systemProperty("com.mojang.eula.agree", "true")
    systemProperty("paplin.test.report", report.get().asFile.absolutePath)
    systemProperty("paplin.test.server", serverName)

    doFirst {
        val directory = serverDirectory.get().asFile
        directory.resolve("world").deleteRecursively()
        directory.mkdirs()
        report.get().asFile.delete()
        directory.resolve("server.properties").writeText(
            """
            level-type=flat
            online-mode=false
            server-ip=127.0.0.1
            server-port=0
            """.trimIndent(),
        )
    }

    doLast {
        val file = report.get().asFile
        if (!file.exists()) throw GradleException("The $label server stopped without a test report")
        val lines = file.readLines()
        lines.forEach { println("$label $it") }
        if (lines.isEmpty() || lines.any { it.startsWith("FAILED") }) throw GradleException("Tests on $label failed")
    }
}

fun registerPurpurTest(
    name: String,
    minecraft: String,
    build: String,
): TaskProvider<RunServer> {
    val server = configurations.create("${name}Server")
    dependencies.add(server.name, "org.purpurmc:purpur-server:$minecraft:$build@jar")
    return registerServerTest(name, "Purpur", minecraft) {
        serverJar(layout.file(server.elements.map { it.single().asFile }))
    }
}

val paperTest = registerServerTest("paperTest", "Paper", libs.versions.minecraft.get())

// 26.4.1.build.2669-experimental -> version 26.4.1, build 2669
val (purpurMinecraft, purpurBuild) =
    libs.versions.purpur
        .get()
        .substringBefore("-")
        .split(".build.")
val purpurTest = registerPurpurTest("purpurTest", purpurMinecraft, purpurBuild)

val olderTests =
    olderMinecraftVersions.flatMap {
        listOf(registerServerTest("paper${it}Test", "Paper", it), registerPurpurTest("purpur${it}Test", it, "latest"))
    }

tasks.register("serverTest") {
    group = "verification"
    description = "Runs the tests in this module on Paper and Purpur, on every supported Minecraft version."
    dependsOn(paperTest, purpurTest, olderTests)
}
