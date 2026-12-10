package xmastown.delivery

final case class Destination(city: String, distanceKm: Int, crossesSea: Boolean, crossesOcean: Boolean):

  def isNearForDeliveries: Boolean = distanceKm <= Destination.NearForDeliveriesLimitKm

  def crossesWater: Boolean = crossesSea || crossesOcean

  def isNear: Boolean = distanceKm < 500

object Destination:
  val NearForDeliveriesLimitKm = 500
