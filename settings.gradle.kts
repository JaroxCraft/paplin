pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

rootProject.name = "paplin-parent"

// Libraries: the project name is the artifact ID
include("paplin")
include("paplin-purpur")

// Runs the libraries on a real server, never published
include("test-plugin")
