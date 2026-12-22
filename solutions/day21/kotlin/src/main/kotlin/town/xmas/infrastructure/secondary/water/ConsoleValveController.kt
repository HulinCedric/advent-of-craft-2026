package town.xmas.infrastructure.secondary.water

import org.springframework.stereotype.Component
import town.xmas.application.ports.ValveController
import town.xmas.domain.WaterAllocation

@Component
class ConsoleValveController : ValveController {
    override fun apply(allocations: List<WaterAllocation>) {
        allocations.forEach { allocation ->
            println("Vanne ouverte pour ${allocation.zoneName} : ${allocation.litres} L")
        }
    }
}
