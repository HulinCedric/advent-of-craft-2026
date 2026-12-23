package town.xmas.water

/** What a consumer's meter recorded last night, in litres. */
final case class Reading(consumer: Consumer, litres: Int)

final case class WaterNetwork(reservoirLitres: Int, readings: List[Reading]):
  def lastNight(consumer: Consumer): Int =
    readings.filter(_.consumer == consumer).map(_.litres).sum
