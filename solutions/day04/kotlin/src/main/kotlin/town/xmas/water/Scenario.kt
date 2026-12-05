package town.xmas.water

import java.time.Instant
import java.util.UUID

data class Station(val id: UUID, val name: String)
data class Measurement(val stationId: UUID, val pressure: Double, val recordedAt: Instant)
data class StationHealth(val stationName: String, val pressure: Double, val recordedAt: Instant?)

data class Scenario(val stations: List<Station>, val measurements: Map<UUID, Measurement>)

fun createScenario(stationCount: Int): Scenario {
    require(stationCount >= 0)
    val recordedAt = Instant.parse("2026-12-24T08:00:00Z")
    val stations = (1..stationCount).map { number ->
        val id = UUID.fromString("00000000-0000-0000-0000-${number.toString().padStart(12, '0')}")
        Station(id, "Station $number")
    }
    return Scenario(stations, stations.associate { it.id to Measurement(it.id, 4.2, recordedAt) })
}
