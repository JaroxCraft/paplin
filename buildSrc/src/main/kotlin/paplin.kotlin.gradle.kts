// Every module, published or not

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

val libs = the<VersionCatalogsExtension>().named("libs")

group = "de.jarox"
version = "${property("paplinVersion")}+${libs.findVersion("minecraft").get()}"

repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        name = "CentralSnapshots"
        mavenContent { snapshotsOnly() }
        content { includeGroup("dev.jorel") }
    }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}
