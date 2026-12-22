package town.xmas.application.ports

import town.xmas.application.DistributionRequest
import town.xmas.domain.WaterAllocation

interface DistributeWater {
    fun execute(request: DistributionRequest): List<WaterAllocation>
}
