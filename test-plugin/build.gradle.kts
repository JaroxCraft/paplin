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

val purpurServer = configurations.create("purpurServer")

dependencies {
    implementation(project(":paplin"))
    implementation(project(":paplin-purpur"))
    implementation(project(":paplin-coroutines"))
    implementation(libs.commandapi.paper.shade)
    implementation(kotlin("test"))

    // 26.4.1.build.2669-experimental -> version 26.4.1, build 2669
    val (version, build) =
        libs.versions.purpur
            .get()
            .substringBefore("-")
            .split(".build.")
    purpurServer("org.purpurmc:purpur-server:$version:$build@jar")
}

tasks.processResources {
    val properties = mapOf("version" to version, "minecraft" to libs.versions.minecraft.get())
    inputs.properties(properties)
    filesMatching("paper-plugin.yml") { expand(properties) }
}

fun registerServerTest(
    name: String,
    serverName: String,
    configure: RunServer.() -> Unit = {},
) = tasks.register<RunServer>(name) {
    group = "verification"
    description = "Starts a $serverName server that runs the tests in this module and stops again."

    val serverDirectory = layout.buildDirectory.dir(name)
    val report = serverDirectory.map { it.file("paplin-tests.txt") }

    minecraftVersion(libs.versions.minecraft.get())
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
        if (!file.exists()) throw GradleException("The $serverName server stopped without a test report")
        val lines = file.readLines()
        lines.forEach { println("$serverName $it") }
        if (lines.isEmpty() || lines.any { it.startsWith("FAILED") }) throw GradleException("Tests on $serverName failed")
    }
}

val paperTest = registerServerTest("paperTest", "Paper")

val purpurTest =
    registerServerTest("purpurTest", "Purpur") {
        serverJar(layout.file(purpurServer.elements.map { it.single().asFile }))
    }

tasks.register("serverTest") {
    group = "verification"
    description = "Runs the tests in this module on Paper and Purpur."
    dependsOn(paperTest, purpurTest)
}
