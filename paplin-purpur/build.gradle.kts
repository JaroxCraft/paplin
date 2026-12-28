plugins {
    id("paplin.library")
}

description = "Purpur features for Paplin plugins, safe to call on Paper"

repositories {
    maven("https://repo.purpurmc.org/snapshots") {
        name = "Purpur"
        content { includeGroup("org.purpurmc.purpur") }
    }
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "Paper"
    }
}

dependencies {
    api(project(":paplin"))
    compileOnly(libs.purpur.api)
}
