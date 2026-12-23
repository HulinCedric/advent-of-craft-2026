package town.xmas.water

import io.kotest.property.Arb
import io.kotest.property.Shrinker
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.int

/** What Kotest can hand to a property: pass these to `checkAll`. */
object Generators {

    private val litres: Arb<Int> = Arb.int(0..10_000)

    /** From 0 to 20,000 litres. */
    val reservoirs: Arb<Int> = Arb.int(0..20_000)

    /** One proposal per consumer, any quantity, any priority. */
    val proposals: Arb<List<AllocationProposal>> = arbitrary(ProposalsShrinker) {
        Consumer.entries.map { consumer ->
            AllocationProposal(consumer, litres.bind(), Arb.enum<Priority>().bind())
        }
    }

    /** A whole night in town: a reservoir and last night's meters. */
    val networks: Arb<WaterNetwork> = arbitrary(NetworkShrinker) {
        WaterNetwork(reservoirs.bind(), Consumer.entries.map { consumer -> Reading(consumer, litres.bind()) })
    }

    private object ProposalsShrinker : Shrinker<List<AllocationProposal>> {
        override fun shrink(value: List<AllocationProposal>) = shrinkEach(
            value,
            halved = { it.copy(requestedLitres = it.requestedLitres / 2) },
            smaller = { proposal -> smaller(proposal.requestedLitres).map { proposal.copy(requestedLitres = it) } },
        )
    }

    private object NetworkShrinker : Shrinker<WaterNetwork> {
        override fun shrink(value: WaterNetwork) =
            smaller(value.reservoirLitres).map { value.copy(reservoirLitres = it) } +
                shrinkEach(
                    value.readings,
                    halved = { it.copy(litres = it.litres / 2) },
                    smaller = { reading -> smaller(reading.litres).map { reading.copy(litres = it) } },
                ).map { value.copy(readings = it) }
    }

    private fun <T> shrinkEach(all: List<T>, halved: (T) -> T, smaller: (T) -> List<T>): List<List<T>> = buildList {
        val allHalved = all.map(halved)
        if (allHalved != all) add(allHalved)
        all.forEachIndexed { index, item ->
            smaller(item).forEach { candidate -> add(all.toMutableList().also { it[index] = candidate }) }
        }
    }

    private fun smaller(litres: Int): List<Int> =
        generateSequence(litres) { it / 2 }.takeWhile { it > 0 }.map { litres - it }.toList()
}
