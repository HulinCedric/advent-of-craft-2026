package town.xmas.dashboard.domain

import town.xmas.domain.WaterAllocation

class AllocationNotificationPolicy {
    fun forAllocations(allocations: List<WaterAllocation>): List<Notification> =
        allocations.map { allocation ->
            Notification(
                allocation.zoneName,
                allocation.litres,
                allocation.priority.toString(),
            )
        }

    data class Notification(val zone: String, val litres: Int, val priority: String)
}
