plugins {
    id("paplin.library")
}

description = "Idiomatic Kotlin for Minecraft Paper plugins"

dependencies {
    compileOnly(libs.commandapi.paper.core)
    api(libs.commandapi.kotlin.paper)
}
