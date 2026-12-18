package town.maintenance

import java.time.Duration
import java.time.Instant
import java.util.EnumMap
import town.Station

class PermitOffice(private val length: Duration) {
    private val permits = EnumMap<Station, Permit>(Station::class.java)

    fun issue(station: Station, at: Instant) {
        permits[station] = Permit(station, at, at.plus(length))
    }

    fun withdraw(station: Station) {
        permits.remove(station)
    }

    fun covers(station: Station, at: Instant): Boolean = permits[station]?.valid(at) ?: false
}
