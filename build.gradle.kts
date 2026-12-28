plugins {
    id("org.jetbrains.dokka")
    id("org.jlleitschuh.gradle.ktlint")
}

repositories {
    mavenCentral()
}

// The API reference of all modules on one site: ./gradlew dokkaGenerateHtml
dokka {
    moduleName = "Paplin"
}

dependencies {
    dokka(project(":paplin"))
    dokka(project(":paplin-purpur"))
    dokka(project(":paplin-coroutines"))
    dokka(project(":paplin-config"))
}
