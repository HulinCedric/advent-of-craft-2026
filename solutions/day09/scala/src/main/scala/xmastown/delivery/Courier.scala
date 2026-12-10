package xmastown.delivery

enum Courier(val ledgerCode: String):
  case Email extends Courier("EML")
  case Drone extends Courier("DRN")
  case ClassicSleigh extends Courier("SLG")
  case MagicSleighForHeavyGifts extends Courier("SLG_MAGIC")
  case MagicSleighAcrossWater extends Courier("SLG_MAGIC")
  case MagicTruck extends Courier("TRK_MAGIC")

  def carries(gift: Gift, destination: Option[Destination]): Boolean =
    val near = destination.exists(_.isNearForDeliveries)
    this match
      case Email => gift.isDigital
      case Drone => near && gift.fitsADrone
      case ClassicSleigh => near && gift.fitsAClassicSleigh && !gift.fitsADrone
      case MagicSleighForHeavyGifts => near && !gift.fitsAClassicSleigh
      case MagicSleighAcrossWater => destination.exists(_.crossesWater)
      case MagicTruck => gift.isDigital || destination.isDefined
