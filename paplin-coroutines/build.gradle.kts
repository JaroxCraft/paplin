plugins {
    id("paplin.library")
    id("paplin.paper")
}

description = "Coroutines for Paplin plugins"

dependencies {
    api(project(":paplin"))
    api(libs.kotlinx.coroutines)
}
