package town.registry

import java.time.Duration
import java.util.Properties

class Settings private constructor(private val values: Properties) {
    fun duration(key: String): Duration = Duration.parse(text(key))

    fun flag(key: String): Boolean = text(key).toBoolean()

    fun number(key: String): Int = text(key).toInt()

    fun text(key: String): String {
        val value = values.getProperty(key)
        check(!value.isNullOrBlank()) { "No setting $key" }
        return value.trim()
    }

    companion object {
        private const val FILE = "/watchmaker.properties"

        fun load(): Settings {
            val stream = Settings::class.java.getResourceAsStream(FILE) ?: error("Missing $FILE on the classpath")
            return Settings(Properties().apply { stream.use { load(it) } })
        }
    }
}
