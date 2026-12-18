package town.bell

import java.time.Instant
import town.Station
import town.desk.Roster
import town.history.Alarm
import town.history.Escalation
import town.history.Level
import town.registry.Settings
import town.registry.StationRegistry

class BellTower(
    private val roster: Roster,
    private val escalation: Escalation,
    private val registry: StationRegistry,
    settings: Settings,
) {
    private val tower = settings.text("bell.tower")
    private val rounds = settings.number("bell.rounds")

    fun rings(alarm: Alarm, at: Instant): Boolean {
        if (alarm.level != Level.RED) return false
        return roster.deskEmpty || escalation.due(alarm, at)
    }

    fun pealFor(station: Station): Peal = Peal(tower, registry.profile(station).peal, rounds)

    companion object {
        const val CALLSIGN = "BELL"
    }
}
