package town.xmas.water

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class DistributionTest : StringSpec({

    "everyone is served when the reservoir is full" {
        val night = Distribution.distribute(
            10_000,
            listOf(
                AllocationProposal(Consumer.HOMES, 1_200, Priority.HIGH),
                AllocationProposal(Consumer.REPAIRS, 500, Priority.NORMAL),
                AllocationProposal(Consumer.FACTORY, 1_300, Priority.NORMAL),
            ),
        )

        night.delivered(Consumer.HOMES) shouldBe 1_200
        night.delivered(Consumer.REPAIRS) shouldBe 500
        night.delivered(Consumer.FACTORY) shouldBe 1_300
        night.remainingLitres shouldBe 7_000
    }

    "higher priority is served first" {
        val night = Distribution.distribute(
            4_000,
            listOf(
                AllocationProposal(Consumer.FACTORY, 3_000, Priority.LOW),
                AllocationProposal(Consumer.HOMES, 3_000, Priority.CRITICAL),
            ),
        )

        night.delivered(Consumer.HOMES) shouldBe 3_000
        night.delivered(Consumer.FACTORY) shouldBe 1_000
    }

    "a shortage is shared in proportion to the requests" {
        val night = Distribution.distribute(
            3_000,
            listOf(
                AllocationProposal(Consumer.HOMES, 2_000, Priority.NORMAL),
                AllocationProposal(Consumer.REPAIRS, 4_000, Priority.NORMAL),
            ),
        )

        night.delivered(Consumer.HOMES) shouldBe 1_000
        night.delivered(Consumer.REPAIRS) shouldBe 2_000
        night.remainingLitres shouldBe 0
    }

    "a litre that cannot be split stays in the reservoir" {
        val night = Distribution.distribute(
            1,
            listOf(
                AllocationProposal(Consumer.HOMES, 2, Priority.CRITICAL),
                AllocationProposal(Consumer.REPAIRS, 2, Priority.CRITICAL),
            ),
        )

        night.totalDelivered + night.remainingLitres shouldBe 1
    }

    "homes get a margin on cold nights" {
        val town = ChristmasTown(ForecastOptimizer())

        val night = town.night(
            WaterNetwork(
                20_000,
                listOf(
                    Reading(Consumer.HOMES, 1_000),
                    Reading(Consumer.REPAIRS, 400),
                ),
            ),
        )

        night.delivered(Consumer.HOMES) shouldBe 1_100
        night.delivered(Consumer.REPAIRS) shouldBe 400
    }
})
