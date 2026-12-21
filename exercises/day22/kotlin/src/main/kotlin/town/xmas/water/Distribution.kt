package town.xmas.water

import kotlin.math.roundToInt

object Distribution {

    fun distribute(reservoirLitres: Int, proposals: List<AllocationProposal>): NightResult {
        val tiers = proposals.groupBy { it.priority }.toSortedMap()

        val deliveries = mutableMapOf<Consumer, Int>()
        var remaining = reservoirLitres

        for (tier in tiers.values) {
            val tierDemand = tier.sumOf { it.requestedLitres }
            if (tierDemand <= remaining) {
                tier.forEach { deliveries[it.consumer] = it.requestedLitres }
                remaining -= tierDemand
            } else {
                // Not enough for this tier: share what is left fairly, in proportion to each request.
                for (proposal in tier) {
                    val share = (remaining.toDouble() * proposal.requestedLitres / tierDemand).roundToInt()
                    deliveries[proposal.consumer] = share
                }
                remaining = 0
            }
        }

        return NightResult(deliveries, remaining)
    }
}
