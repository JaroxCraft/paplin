package de.jarox.paplin.config

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

@Serializable
data class Settings(
    val maxPlayers: Int = 10,
    val welcome: @Contextual Component = Component.text("Hi", NamedTextColor.GREEN),
    val worlds: Map<String, Int> = mapOf("world" to 1),
)

class ConfigFileTest :
    StringSpec({
        fun open(path: Path) = ConfigFile(path, serializer<Settings>(), Settings())

        fun file() = tempdir().toPath().resolve("plugin/config.yml")

        "a missing file is created with the defaults" {
            val path = file()
            open(path).value shouldBe Settings()
            path.readText() shouldContain "maxPlayers: 10"
            path.readText() shouldContain "<green>Hi"
            open(path).value shouldBe Settings()
        }

        "missing options get defaults, unknown ones are ignored" {
            val path = file()
            open(path)
            path.writeText("maxPlayers: 20\nremoved: true\n")
            open(path).value shouldBe Settings(maxPlayers = 20)
        }

        "an invalid file names the line and keeps the last value" {
            val path = file()
            val config = open(path)
            path.writeText("worlds: {}\nmaxPlayers: many\n")
            val exception = shouldThrow<ConfigException> { config.reload() }
            exception.message shouldContain "config.yml, line 2"
            config.value shouldBe Settings()
        }

        "the delegate returns the new value after an update" {
            val path = file()
            val config = open(path)
            val settings by config
            config.update { it.copy(maxPlayers = 5) }
            settings.maxPlayers shouldBe 5
            open(path).value.maxPlayers shouldBe 5
            path.resolveSibling("config.yml.tmp").exists() shouldBe false
        }

        "an empty file means all defaults" {
            val path = file()
            open(path)
            path.writeText("# nothing here\n")
            open(path).value shouldBe Settings()
        }
    })
