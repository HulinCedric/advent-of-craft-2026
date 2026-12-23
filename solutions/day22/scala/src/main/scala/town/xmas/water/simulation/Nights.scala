package town.xmas.water.simulation

import java.util.Random
import town.xmas.water.{Consumer, Reading, WaterNetwork}

/** Winter nights in Christmas Town, the same ones every run. */
private[simulation] object Nights:
  val WinterSeed = 2212L

  def tonight: WaterNetwork = WaterNetwork(
    10_000,
    List(
      Reading(Consumer.Homes, 1_500),
      Reading(Consumer.Repairs, 900),
      Reading(Consumer.Factory, 1_300),
      Reading(Consumer.AiCooling, 2_500)
    )
  )

  def random(random: Random): WaterNetwork =
    val reservoir = between(random, 500, 14_000)
    val homes = between(random, 400, 2_200)
    val repairs = between(random, 100, 1_200)
    val factory = between(random, 300, 2_500)
    val cooling = between(random, 500, 3_000)
    WaterNetwork(
      reservoir,
      List(
        Reading(Consumer.Homes, homes),
        Reading(Consumer.Repairs, repairs),
        Reading(Consumer.Factory, factory),
        Reading(Consumer.AiCooling, cooling)
      )
    )

  private def between(random: Random, min: Int, max: Int): Int = min + random.nextInt(max - min + 1)
