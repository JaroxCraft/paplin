plugins {
    id("paplin.library")
    id("paplin.paper")
    alias(libs.plugins.kotlin.serialization)
}

description = "Typed YAML configs for Paplin plugins"

dependencies {
    api(project(":paplin"))
    api(libs.kotlinx.serialization)
    implementation(libs.kaml)
}
