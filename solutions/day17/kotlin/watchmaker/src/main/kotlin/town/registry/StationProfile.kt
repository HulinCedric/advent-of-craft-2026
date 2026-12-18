package town.registry

import java.time.Duration
import town.Station

data class StationProfile(
    val station: Station,
    val intake: Duration,
    val hold: Duration?,
    val feeds: Station?,
    val code: String,
    val peal: String,
    val since: Int,
)
