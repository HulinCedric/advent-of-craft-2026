package town.xmas.water

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.enum
import io.kotest.property.checkAll
import town.xmas.water.Generators.networks
import town.xmas.water.Generators.proposals
import town.xmas.water.Generators.reservoirs

/**
 * Properties hold for every input Kotest generates (1,000 tries by default), not just for a few examples.
 * When one fails, Kotest shrinks the input to the smallest counterexample it can find and prints it.
 */
class WaterAgreementProperties : StringSpec({

    "nobody receives more than they asked for" {
        checkAll(reservoirs, proposals) { reservoirLitres, proposals ->
            val night = Distribution.distribute(reservoirLitres, proposals)

            for (proposal in proposals) {
                night.delivered(proposal.consumer) shouldBeLessThanOrEqual proposal.requestedLitres
            }
        }
    }

    "article I: every litre is accounted for" {
        checkAll(reservoirs, proposals) { reservoirLitres, proposals ->
            val night = Distribution.distribute(reservoirLitres, proposals)

            night.remainingLitres shouldBeGreaterThanOrEqual 0
            night.totalDelivered + night.remainingLitres shouldBe reservoirLitres
        }
    }

    "article II: essential needs come first" {
        checkAll(reservoirs, proposals) { reservoirLitres, proposals ->
            val night = Distribution.distribute(reservoirLitres, proposals)

            val essentialsShort = proposals
                .filter { it.consumer.need == Need.ESSENTIAL }
                .any { night.delivered(it.consumer) < it.requestedLitres }
            if (essentialsShort) {
                proposals
                    .filter { it.consumer.need == Need.DISCRETIONARY }
                    .forEach { night.delivered(it.consumer) shouldBe 0 }
            }
        }
    }

    "article III: the AI cannot decide for the town" {
        checkAll(reservoirs, proposals, Arb.enum<Priority>()) { reservoirLitres, proposals, selfAssigned ->
            val askedDifferently = proposals.map {
                if (it.consumer == Consumer.AI_COOLING) it.copy(priority = selfAssigned) else it
            }

            val night = Distribution.distribute(reservoirLitres, proposals)
            val otherNight = Distribution.distribute(reservoirLitres, askedDifferently)

            for (consumer in Consumer.entries) {
                otherNight.delivered(consumer) shouldBe night.delivered(consumer)
            }
        }
    }

    "the town keeps its promises every night" {
        checkAll(networks) { network ->
            val night = ChristmasTown(ForecastOptimizer()).night(network)

            night.totalDelivered + night.remainingLitres shouldBe network.reservoirLitres
        }
    }
})
