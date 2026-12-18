package town.intake

import java.time.Instant
import town.Station

data class Signal(val at: Instant, val station: Station, val kind: Kind) {
    enum class Kind { WATCH, TRIP, CLEAR }
}
