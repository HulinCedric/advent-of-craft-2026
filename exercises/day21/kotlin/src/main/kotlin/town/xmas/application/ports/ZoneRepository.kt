package town.xmas.application.ports

import town.xmas.domain.WaterAllocation
import town.xmas.domain.WaterZone

interface ZoneRepository {
    fun listDemandingZones(): List<WaterZone>

    fun saveAllocations(allocations: List<WaterAllocation>)
}
