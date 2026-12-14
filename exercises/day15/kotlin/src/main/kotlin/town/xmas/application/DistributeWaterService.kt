package town.xmas.application

import org.springframework.stereotype.Service
import town.xmas.application.ports.DashboardNotifier
import town.xmas.application.ports.DistributeWater
import town.xmas.application.ports.ValveController
import town.xmas.application.ports.ZoneRepository
import town.xmas.domain.DistributionRule
import town.xmas.domain.WaterAllocation

@Service
class DistributeWaterService(
    private val zones: ZoneRepository,
    private val valves: ValveController,
    private val dashboard: DashboardNotifier,
) : DistributeWater {
    override fun execute(request: DistributionRequest): List<WaterAllocation> {
        val candidates = zones.listDemandingZones()
        val allocations = DistributionRule.plan(candidates, request.availableLitres)

        zones.saveAllocations(allocations)
        valves.apply(allocations)
        dashboard.notifyDashboard(allocations)
        return allocations
    }
}
