package town.xmas.water

final case class NightResult(deliveries: Map[Consumer, Int], remainingLitres: Int):
  def delivered(consumer: Consumer): Int = deliveries.getOrElse(consumer, 0)

  def totalDelivered: Int = deliveries.values.sum
