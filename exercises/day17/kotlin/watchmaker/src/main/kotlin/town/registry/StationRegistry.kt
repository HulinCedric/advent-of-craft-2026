package town.registry

import java.time.Duration
import java.util.EnumMap
import town.Station

class StationRegistry private constructor(private val profiles: Map<Station, StationProfile>) {
    fun profile(station: Station): StationProfile = profiles.getValue(station)

    fun all(): Collection<StationProfile> = profiles.values

    fun byCode(code: String): Station? = profiles.values.firstOrNull { it.code == code }?.station

    companion object {
        private const val FILE = "/stations.tsv"

        fun load(): StationRegistry {
            val stream = StationRegistry::class.java.getResourceAsStream(FILE) ?: error("Missing $FILE on the classpath")
            val profiles = EnumMap<Station, StationProfile>(Station::class.java)
            stream.bufferedReader().useLines { lines ->
                lines.filterNot { it.isBlank() || it.startsWith("#") }
                    .map(::parse)
                    .forEach { profiles[it.station] = it }
            }
            Station.entries.forEach { check(it in profiles) { "No profile for $it" } }
            return StationRegistry(profiles)
        }

        private fun parse(line: String): StationProfile {
            val cells = line.trim().split(Regex("\\s+"))
            check(cells.size == 7) { "Expected 7 columns: $line" }
            return StationProfile(
                station = Station.valueOf(cells[0]),
                intake = Duration.ofSeconds(cells[1].toLong()),
                hold = cells[2].orNull()?.let { Duration.ofSeconds(it.toLong()) },
                feeds = cells[3].orNull()?.let(Station::valueOf),
                code = cells[4],
                peal = cells[5],
                since = cells[6].toInt(),
            )
        }

        private fun String.orNull(): String? = takeUnless { it == "-" }
    }
}
