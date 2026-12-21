package town.xmas.water.simulation

import town.xmas.water.Consumer
import town.xmas.water.Reading
import town.xmas.water.WaterNetwork
import java.util.Random

/** Winter nights in Christmas Town, the same ones every run. */
internal object Nights {

    const val WINTER_SEED = 2212L

    fun tonight() = WaterNetwork(
        10_000,
        listOf(
            Reading(Consumer.HOMES, 1_500),
            Reading(Consumer.REPAIRS, 900),
            Reading(Consumer.FACTORY, 1_300),
            Reading(Consumer.AI_COOLING, 2_500),
        ),
    )

    fun random(random: Random) = WaterNetwork(
        random.between(500, 14_000),
        listOf(
            Reading(Consumer.HOMES, random.between(400, 2_200)),
            Reading(Consumer.REPAIRS, random.between(100, 1_200)),
            Reading(Consumer.FACTORY, random.between(300, 2_500)),
            Reading(Consumer.AI_COOLING, random.between(500, 3_000)),
        ),
    )

    private fun Random.between(min: Int, max: Int): Int = min + nextInt(max - min + 1)
}
