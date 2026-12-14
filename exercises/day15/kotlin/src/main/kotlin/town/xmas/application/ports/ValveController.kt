package town.xmas.application.ports

import town.xmas.domain.WaterAllocation

interface ValveController {
    fun apply(allocations: List<WaterAllocation>)
}
