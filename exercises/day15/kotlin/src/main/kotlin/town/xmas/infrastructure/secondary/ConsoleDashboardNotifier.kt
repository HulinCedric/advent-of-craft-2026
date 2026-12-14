package town.xmas.infrastructure.secondary

import org.springframework.stereotype.Component
import town.xmas.application.ports.DashboardNotifier
import town.xmas.domain.WaterAllocation

@Component
class ConsoleDashboardNotifier : DashboardNotifier {
    override fun notifyDashboard(allocations: List<WaterAllocation>) {
        println("Tableau de bord mis à jour : ${allocations.size} zones alimentées.")
    }
}
