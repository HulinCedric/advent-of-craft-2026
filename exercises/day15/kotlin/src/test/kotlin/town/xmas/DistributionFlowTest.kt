package town.xmas

import kotlin.test.Test
import kotlin.test.assertEquals
import town.xmas.application.DistributeWaterService
import town.xmas.application.DistributionRequest
import town.xmas.application.ports.DashboardNotifier
import town.xmas.application.ports.ValveController
import town.xmas.application.ports.ZoneRepository
import town.xmas.domain.WaterAllocation
import town.xmas.domain.WaterZone
import town.xmas.domain.ZonePriority

class DistributionFlowTest {
    @Test
    fun allocatesWaterAndNotifiesTheDashboard() {
        val zones = RecordingZoneRepository(
            listOf(
                WaterZone(
                    "network-repair",
                    "Atelier de réparation du réseau",
                    20,
                    ZonePriority.REPAIR_WORKSHOP,
                ),
                WaterZone(
                    "decorations",
                    "Atelier de décorations",
                    40,
                    ZonePriority.NON_ESSENTIAL,
                ),
            ),
        )
        val valves = RecordingValveController()
        val dashboard = RecordingDashboardNotifier()
        val useCase = DistributeWaterService(zones, valves, dashboard)

        val allocations = useCase.execute(DistributionRequest(30))

        assertEquals(2, allocations.size)
        assertEquals("network-repair", allocations[0].zoneId)
        assertEquals(20, allocations[0].litres)
        assertEquals("decorations", allocations[1].zoneId)
        assertEquals(10, allocations[1].litres)
        assertEquals(allocations, zones.saved)
        assertEquals(allocations, valves.applied)
        assertEquals(allocations, dashboard.notified)
    }

    private class RecordingZoneRepository(
        private val candidates: List<WaterZone>,
    ) : ZoneRepository {
        var saved: List<WaterAllocation> = emptyList()

        override fun listDemandingZones(): List<WaterZone> = candidates

        override fun saveAllocations(allocations: List<WaterAllocation>) {
            saved = allocations
        }
    }

    private class RecordingValveController : ValveController {
        var applied: List<WaterAllocation> = emptyList()

        override fun apply(allocations: List<WaterAllocation>) {
            applied = allocations
        }
    }

    private class RecordingDashboardNotifier : DashboardNotifier {
        var notified: List<WaterAllocation> = emptyList()

        override fun notifyDashboard(allocations: List<WaterAllocation>) {
            notified = allocations
        }
    }
}
