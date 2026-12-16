package town.intake

import java.time.Instant
import java.util.EnumMap
import town.Station
import town.registry.StationRegistry

internal class ContactLog(private val registry: StationRegistry) {
    private val readings = EnumMap<Station, Instant>(Station::class.java)

    fun record(signal: Signal): Boolean {
        val first = readings.put(signal.station, signal.at)
        val window = registry.profile(signal.station).intake
        if (first == null || signal.at.isAfter(first.plus(window))) return false
        reset(signal.station)
        return true
    }

    fun reset(station: Station) {
        readings.remove(station)
    }
}
