import xyz.jpenilla.runpaper.task.RunServer

plugins {
    id("paplin.kotlin")
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
}

dependencies {
    implementation(project(":paplin"))
    implementation(libs.commandapi.paper.shade)
    implementation(kotlin("test"))
}

tasks.processResources {
    val properties = mapOf("version" to version, "minecraft" to libs.versions.minecraft.get())
    inputs.properties(properties)
    filesMatching("paper-plugin.yml") { expand(properties) }
}

tasks.register<RunServer>("serverTest") {
    group = "verification"
    description = "Starts a Paper server that runs the tests in this module and stops again."

    val serverDirectory = layout.buildDirectory.dir("server-test")
    val report = serverDirectory.map { it.file("paplin-tests.txt") }

    minecraftVersion(libs.versions.minecraft.get())
    pluginJars(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = serverDirectory
    systemProperty("com.mojang.eula.agree", "true")
    systemProperty("paplin.test.report", report.get().asFile.absolutePath)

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
        if (!file.exists()) throw GradleException("The server stopped without a test report")
        val lines = file.readLines()
        lines.forEach(::println)
        if (lines.isEmpty() || lines.any { it.startsWith("FAILED") }) throw GradleException("Server tests failed")
    }
}
