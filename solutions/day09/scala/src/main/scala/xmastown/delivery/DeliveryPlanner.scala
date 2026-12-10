package xmastown.delivery

class DeliveryPlanner(ledger: DeliveryLedger):

  var verbose: Boolean = false

  def chooseDeliveryMethod(gift: Gift, destination: Destination): Unit =
    Option(gift).foreach: gift =>
      recordCouriers(gift, Option(destination))
      reportWhenSkipped(gift, Option(destination))

  private def recordCouriers(gift: Gift, destination: Option[Destination]): Unit =
    DeliveryPlanner.Couriers
      .filter(_.carries(gift, destination))
      .foreach(courier => ledger.record(gift, courier.ledgerCode))

  private def reportWhenSkipped(gift: Gift, destination: Option[Destination]): Unit =
    if verbose && !Courier.MagicTruck.carries(gift, destination) then
      println("No destination for " + gift.id + ", skipped")

object DeliveryPlanner:
  private val Couriers = List(
    Courier.Email,
    Courier.Drone,
    Courier.ClassicSleigh,
    Courier.MagicSleighForHeavyGifts,
    Courier.MagicSleighAcrossWater,
    Courier.MagicTruck
  )
