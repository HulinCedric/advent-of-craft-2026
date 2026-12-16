package town.desk

import java.time.Instant
import town.history.Alarm
import town.history.IncidentBook
import town.history.Level
import town.maintenance.PermitOffice
import town.registry.Topology

class Suppression(
    private val permits: PermitOffice,
    private val topology: Topology,
    private val book: IncidentBook,
) {
    internal fun hides(alarm: Alarm, at: Instant): Boolean {
        if (alarm.level == Level.RED) return false
        if (permits.covers(alarm.station, at)) return true
        return topology.supplierOf(alarm.station)?.let(book::open)?.level == Level.RED
    }
}
