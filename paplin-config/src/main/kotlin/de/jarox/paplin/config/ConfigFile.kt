package de.jarox.paplin.config

import com.charleskorn.kaml.EmptyYamlDocumentException
import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlConfiguration
import com.charleskorn.kaml.YamlException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import kotlinx.serialization.serializer
import org.bukkit.plugin.Plugin
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.reflect.KProperty

/**
 * Loads a YAML file from the folder of the plugin. If it does not exist, it is created with [default].
 *
 * ```kotlin
 * @Serializable
 * data class Settings(
 *     val maxPlayers: Int = 10,
 *     val welcome: @Contextual Component = mini("<green>Welcome!"),
 * )
 *
 * val settingsFile = configFile("config.yml", Settings())
 * val settings by settingsFile
 * ```
 *
 * Options that are missing in the file get the default of their property. Unknown options are ignored, so old files
 * still work after you remove one.
 *
 * @throws ConfigException if the file is not valid
 */
public inline fun <reified T : Any> Plugin.configFile(
    name: String,
    default: T,
): ConfigFile<T> = ConfigFile(dataFolder.toPath().resolve(name), serializer<T>(), default)

/** The file exists but cannot be read as a config. The message names the file, the line and the problem. */
public class ConfigException(
    message: String,
    cause: Throwable,
) : Exception(message, cause)

/** A typed YAML file, created with [configFile]. */
public class ConfigFile<T : Any>(
    public val path: Path,
    private val serializer: KSerializer<T>,
    default: T,
) {
    /** The content as of the last [reload] or [save]. */
    @Volatile
    public var value: T = default
        private set

    init {
        if (path.exists()) reload() else save(default)
    }

    /**
     * Reads the file again.
     *
     * @throws ConfigException if it is not valid, [value] stays as it was
     */
    public fun reload() {
        value =
            try {
                yaml.decodeFromString(serializer, path.readText())
            } catch (_: EmptyYamlDocumentException) {
                yaml.decodeFromString(serializer, "{}")
            } catch (exception: YamlException) {
                throw ConfigException("${path.name}, line ${exception.line}: ${exception.message}", exception)
            } catch (exception: SerializationException) {
                throw ConfigException("${path.name}: ${exception.message}", exception)
            }
    }

    /** Writes [newValue] to the file. Comments that someone added to the file are lost. */
    public fun save(newValue: T) {
        val text = yaml.encodeToString(serializer, newValue)
        path.parent.createDirectories()
        // A crash while writing must not leave half a file
        val temporary = path.resolveSibling("${path.name}.tmp")
        temporary.writeText(text + "\n")
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING)
        value = newValue
    }

    /** Changes the content and saves it: `update { it.copy(maxPlayers = 20) }`. */
    public fun update(change: (T) -> T) {
        save(change(value))
    }

    /** Always returns the current [value], also after a [reload]: `val settings by settingsFile`. */
    public operator fun getValue(
        thisRef: Any?,
        property: KProperty<*>,
    ): T = value

    private companion object {
        val yaml =
            Yaml(
                serializersModule = SerializersModule { contextual(MiniMessageSerializer) },
                configuration = YamlConfiguration(strictMode = false),
            )
    }
}
