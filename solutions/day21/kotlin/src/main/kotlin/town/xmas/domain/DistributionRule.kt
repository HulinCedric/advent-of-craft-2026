package town.xmas.domain

object DistributionRule {
    fun plan(zones: Iterable<WaterZone>, availableLitres: Int): List<WaterAllocation> {
        var remainingLitres = availableLitres
        val allocations = mutableListOf<WaterAllocation>()

        for (zone in zones.sortedByDescending { it.priority.value }) {
            if (remainingLitres <= 0) {
                break
            }

            val litres = minOf(zone.requestedLitres, remainingLitres)
            if (litres <= 0) {
                continue
            }

            allocations.add(
                WaterAllocation(
                    zone.id,
                    zone.name,
                    litres,
                    zone.priority,
                ),
            )
            remainingLitres -= litres
        }

        return allocations
    }
}
