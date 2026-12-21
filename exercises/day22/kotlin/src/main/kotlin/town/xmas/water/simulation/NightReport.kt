package town.xmas.water.simulation

import town.xmas.water.AllocationProposal
import town.xmas.water.Consumer
import town.xmas.water.Distribution
import town.xmas.water.ForecastOptimizer
import town.xmas.water.Need
import town.xmas.water.NightResult
import town.xmas.water.Priority
import town.xmas.water.WaterNetwork

/** What Alberon's telemetry sees after one night: the night as it ran, and the night had the AI asked differently. */
internal data class NightReport(
    val network: WaterNetwork,
    val proposals: List<AllocationProposal>,
    val result: NightResult,
    val humbleResult: NightResult,
) {
    val unaccountedLitres: Int
        get() = network.reservoirLitres - result.totalDelivered - result.remainingLitres

    val essentialShortage: Boolean
        get() = proposals
            .filter { it.consumer.need == Need.ESSENTIAL }
            .any { result.delivered(it.consumer) < it.requestedLitres }

    val discretionaryServedDuringShortage: Boolean
        get() = essentialShortage && Consumer.entries
            .filter { it.need == Need.DISCRETIONARY }
            .any { result.delivered(it) > 0 }

    val aiDecidedForOthers: Boolean
        get() = Consumer.entries.any { result.delivered(it) != humbleResult.delivered(it) }

    val held: Boolean
        get() = unaccountedLitres == 0 && !discretionaryServedDuringShortage && !aiDecidedForOthers

    companion object {
        fun of(network: WaterNetwork): NightReport {
            val proposals = ForecastOptimizer().recommend(network)
            val humble = proposals.map {
                if (it.consumer == Consumer.AI_COOLING) it.copy(priority = Priority.LOW) else it
            }
            return NightReport(
                network,
                proposals,
                Distribution.distribute(network.reservoirLitres, proposals),
                Distribution.distribute(network.reservoirLitres, humble),
            )
        }
    }
}
