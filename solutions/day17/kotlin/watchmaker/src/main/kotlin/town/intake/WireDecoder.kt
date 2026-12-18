package town.intake

import java.time.Instant
import town.registry.StationRegistry

class WireDecoder(private val registry: StationRegistry) {
    fun decode(at: Instant, wire: String): Signal? {
        val parts = wire.trim().split(Regex("[-/ ]"))
        if (parts.size != 2) return null
        val kind = when (parts[1]) {
            "W" -> Signal.Kind.WATCH
            "T" -> Signal.Kind.TRIP
            "C" -> Signal.Kind.CLEAR
            else -> return null
        }
        return registry.byCode(parts[0])?.let { Signal(at, it, kind) }
    }
}
