package town.xmas.dashboard.domain

class AllocationNotificationPolicy {
    fun forAllocations(allocations: List<ZoneSupply>): List<Notification> =
        allocations.map { allocation ->
            Notification(
                allocation.zone,
                allocation.litres,
                allocation.priority,
            )
        }

    data class Notification(val zone: String, val litres: Int, val priority: String)
}
