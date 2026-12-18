package town.maintenance

import java.time.Instant
import town.Station

data class Permit(val station: Station, val issued: Instant, val expires: Instant) {
    internal fun valid(at: Instant): Boolean = at.isBefore(expires)
}
