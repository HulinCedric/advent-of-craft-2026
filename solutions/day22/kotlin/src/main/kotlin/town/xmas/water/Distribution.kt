package town.xmas.water

object Distribution {

    private val servingOrder = listOf(Need.ESSENTIAL, Need.DISCRETIONARY)

    fun distribute(reservoirLitres: Int, proposals: List<AllocationProposal>): NightResult {
        val deliveries = mutableMapOf<Consumer, Int>()
        var remaining = reservoirLitres

        for (need in servingOrder) {
            val tier = tierOf(need, proposals)
            val shortTier = demandOf(tier) > remaining
            val served = serve(tier, remaining)
            deliveries += served
            remaining -= served.values.sum()
            if (shortTier) break
        }

        return NightResult(deliveries, remaining)
    }

    private fun tierOf(need: Need, proposals: List<AllocationProposal>): List<AllocationProposal> =
        proposals.filter { it.consumer.need == need }

    private fun demandOf(tier: List<AllocationProposal>): Long = tier.sumOf { it.requestedLitres.toLong() }

    private fun serve(tier: List<AllocationProposal>, available: Int): Map<Consumer, Int> {
        val demand = demandOf(tier)
        return tier.associate { proposal ->
            proposal.consumer to
                if (demand <= available) {
                    proposal.requestedLitres
                } else {
                    shareRoundedDown(available, proposal.requestedLitres, demand)
                }
        }
    }

    private fun shareRoundedDown(available: Int, requested: Int, demand: Long): Int =
        (available.toLong() * requested / demand).toInt()
}
