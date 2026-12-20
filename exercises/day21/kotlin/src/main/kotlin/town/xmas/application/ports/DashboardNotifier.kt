package town.xmas.application.ports

import town.xmas.domain.WaterAllocation

interface DashboardNotifier {
    fun notifyDashboard(allocations: List<WaterAllocation>)
}
