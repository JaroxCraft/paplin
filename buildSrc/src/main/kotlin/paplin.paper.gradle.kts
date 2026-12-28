// Compiles against Paper, so the compiler rules out Purpur API in modules that must run on both

plugins {
    id("paplin.kotlin")
    id("io.papermc.paperweight.userdev")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    paperweight.paperDevBundle(libs.findVersion("paper").get().requiredVersion)
}
