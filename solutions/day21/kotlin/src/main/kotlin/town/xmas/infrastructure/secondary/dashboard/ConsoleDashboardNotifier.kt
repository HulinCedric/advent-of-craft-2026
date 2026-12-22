package town.xmas.infrastructure.secondary.dashboard

import org.springframework.stereotype.Component
import town.xmas.application.ports.DashboardNotifier
import town.xmas.dashboard.domain.AllocationNotificationPolicy
import town.xmas.dashboard.domain.ZoneSupply
import town.xmas.domain.WaterAllocation

@Component
class ConsoleDashboardNotifier : DashboardNotifier {
    private val policy = AllocationNotificationPolicy()

    override fun notifyDashboard(allocations: List<WaterAllocation>) {
        val supplies = allocations.map { allocation ->
            ZoneSupply(
                allocation.zoneName,
                allocation.litres,
                allocation.priority.toString(),
            )
        }

        for (notification in policy.forAllocations(supplies)) {
            println(
                "Tableau de bord : ${notification.zone}, ${notification.litres} L (${notification.priority})",
            )
        }
    }
}
