package town.xmas.water

import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class StationHealthServiceTest {
    @Test
    fun `builds a health report for every station in order`() {
        val repository = FakeStationRepository(createScenario(3))
        val report = StationHealthService(repository).getHealthReport()
        val recordedAt = Instant.parse("2026-12-24T08:00:00Z")
        assertEquals((1..3).map { StationHealth("Station $it", 4.2, recordedAt) }, report)
    }

    @Test
    fun `keeps a zero pressure when a measurement is missing`() {
        val station = Station(UUID.randomUUID(), "Dry station")
        val repository = FakeStationRepository(Scenario(listOf(station), emptyMap()))
        assertEquals(
            listOf(StationHealth("Dry station", 0.0, null)),
            StationHealthService(repository).getHealthReport()
        )
    }
}
