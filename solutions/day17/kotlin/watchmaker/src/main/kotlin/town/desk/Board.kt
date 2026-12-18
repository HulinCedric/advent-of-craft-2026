package town.desk

import java.time.Instant
import town.bell.BellTower
import town.history.Alarm
import town.history.IncidentBook

class Board(
    private val book: IncidentBook,
    private val roster: Roster,
    private val suppression: Suppression,
    private val bell: BellTower,
) {
    internal fun paint(at: Instant): List<Tile> =
        book.open()
            .filterNot { it.isSigned(at) }
            .filterNot { suppression.hides(it, at) }
            .sortedBy { it.openedAt }
            .mapNotNull { alarm -> recipient(alarm, at)?.let { Tile(alarm.station, alarm.level, it) } }

    private fun recipient(alarm: Alarm, at: Instant): String? =
        if (bell.rings(alarm, at)) BellTower.CALLSIGN else roster.clerk
}
