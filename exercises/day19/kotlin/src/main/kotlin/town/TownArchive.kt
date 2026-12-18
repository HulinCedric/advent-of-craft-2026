package town

import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.milliseconds

private val INDEX_REBUILD = 800.milliseconds

/** The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it. */
class TownArchive(indexed: Boolean) {
    private val notes = ConcurrentHashMap<String, String>()
    private val indexed = AtomicBoolean(indexed)

    fun notesOf(systemId: String): String = notes[systemId] ?: ""

    suspend fun write(systemId: String, text: String) {
        if (indexed.compareAndSet(false, true)) {
            delay(INDEX_REBUILD)
        }
        notes[systemId] = text
    }
}
