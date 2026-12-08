package xmastown.delivery

class DeliveryPlanner(ledger: DeliveryLedger):

  var verbose: Boolean = false

  def chooseDeliveryMethod(gift: Gift, destination: Destination): Unit =
    if gift != null then
      if gift.isDigital then
        val code = DeliveryManagerHelper.codeFor(DeliveryManagerHelper.EMAIL)
        if code != null then
          ledger.record(gift, code)
      if destination != null then
        if destination.getDistanceKm <= DeliveryManagerHelper.NEAR_LIMIT_KM then
          if DeliveryManagerHelper.isHeavy(gift) then
            ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH))
          else
            ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.CLASSIC_SLEIGH))
        if DeliveryManagerHelper.isWater(destination) then
          ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH))
      else
        if !gift.isDigital then
          if verbose then
            println("No destination for " + gift.getId + ", skipped")
          return
      ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_TRUCK))
