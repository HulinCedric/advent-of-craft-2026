package town.xmas.infrastructure.secondary.dashboard

import org.springframework.stereotype.Component
import town.xmas.application.ports.DashboardNotifier
import town.xmas.dashboard.domain.AllocationNotificationPolicy
import town.xmas.domain.WaterAllocation

@Component
class ConsoleDashboardNotifier : DashboardNotifier {
    private val policy = AllocationNotificationPolicy()

    override fun notifyDashboard(allocations: List<WaterAllocation>) {
        for (notification in policy.forAllocations(allocations)) {
            println(
                "Tableau de bord : ${notification.zone}, ${notification.litres} L (${notification.priority})",
            )
        }
    }
}
