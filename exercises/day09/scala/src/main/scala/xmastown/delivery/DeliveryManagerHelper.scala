package xmastown.delivery

object DeliveryManagerHelper:

  val EMAIL = "EMAIL"
  val CLASSIC_SLEIGH = "CLASSIC_SLEIGH"
  val MAGIC_SLEIGH = "MAGIC_SLEIGH"
  val MAGIC_TRUCK = "MAGIC_TRUCK"

  val NEAR_LIMIT_KM = 500
  val MAX_CLASSIC_SLEIGH_WEIGHT = 30000

  // Converts a delivery mode into its short code
  def codeFor(mode: String): String =
    if mode == null then
      return null
    mode match
      case EMAIL => "EML"
      case CLASSIC_SLEIGH => "SLG"
      case MAGIC_SLEIGH => "SLG_MAGIC"
      case MAGIC_TRUCK => "TRK_MAGIC"
      case _ => null

  def isHeavy(gift: Gift): Boolean = gift.getWeightInGrams > MAX_CLASSIC_SLEIGH_WEIGHT

  def isWater(destination: Destination): Boolean = destination.isCrossesSea || destination.isCrossesOcean
