package town.history

import java.time.Instant
import java.util.EnumMap
import town.Station
import town.registry.StationRegistry

class IncidentBook(private val registry: StationRegistry) {
    private val current = EnumMap<Station, Alarm>(Station::class.java)
    private val entries = mutableListOf<Alarm>()
    private val openings = mutableListOf<(Alarm) -> Unit>()

    fun onOpening(listener: (Alarm) -> Unit) {
        openings += listener
    }

    fun report(station: Station, level: Level, at: Instant) {
        val alarm = current[station]
        if (alarm == null) {
            val opened = Alarm(station, level, at)
            entries += opened
            current[station] = opened
            openings.forEach { it(opened) }
        } else {
            alarm.raise(level, at)
        }
    }

    fun sign(station: Station, at: Instant) {
        val hold = registry.profile(station).hold ?: Signature.STANDARD_HOLD
        open(station)?.sign(Signature(at, hold))
    }

    fun close(station: Station, at: Instant) {
        current.remove(station)?.close(at)
    }

    fun open(station: Station): Alarm? = current[station]

    fun open(): List<Alarm> = current.values.toList()

    fun ledger(): List<Alarm> = entries.toList()
}
