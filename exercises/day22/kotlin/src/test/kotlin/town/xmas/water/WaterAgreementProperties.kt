package town.xmas.water

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.property.checkAll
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
})
