// Everything a module with Paper code needs, published or not

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("io.papermc.paperweight.userdev")
    id("org.jlleitschuh.gradle.ktlint")
}

val libs = the<VersionCatalogsExtension>().named("libs")

fun version(name: String) = libs.findVersion(name).get().requiredVersion

group = "de.jarox"
version = "${property("paplinVersion")}+${version("minecraft")}"

repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        name = "CentralSnapshots"
        mavenContent { snapshotsOnly() }
        content { includeGroup("dev.jorel") }
    }
}

dependencies {
    paperweight.paperDevBundle(version("paper"))
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}
