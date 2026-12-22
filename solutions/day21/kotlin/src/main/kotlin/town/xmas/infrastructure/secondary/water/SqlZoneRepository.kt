package town.xmas.infrastructure.secondary.water

import org.springframework.stereotype.Repository
import town.xmas.application.ports.ZoneRepository
import town.xmas.domain.WaterAllocation
import town.xmas.domain.WaterZone
import town.xmas.domain.ZonePriority
import town.xmas.infrastructure.persistence.AllocationEntity
import town.xmas.infrastructure.persistence.AllocationJpaRepository
import town.xmas.infrastructure.persistence.ZoneJpaRepository

@Repository
class SqlZoneRepository(
    private val zones: ZoneJpaRepository,
    private val allocationRepository: AllocationJpaRepository,
) : ZoneRepository {
    override fun listDemandingZones(): List<WaterZone> =
        zones.findByRequestedLitresGreaterThanOrderByPriorityDesc(0).map { zone ->
            WaterZone(
                zone.id,
                zone.name,
                zone.requestedLitres,
                ZonePriority.fromValue(zone.priority),
            )
        }

    override fun saveAllocations(allocations: List<WaterAllocation>) {
        allocationRepository.saveAll(
            allocations.map { allocation ->
                AllocationEntity(
                    zoneId = allocation.zoneId,
                    zoneName = allocation.zoneName,
                    litres = allocation.litres,
                    priority = allocation.priority.value,
                )
            },
        )
    }
}
