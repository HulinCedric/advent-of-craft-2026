package xmastown.delivery

class DeliveryPlanner(private val ledger: DeliveryLedger) {

    var verbose: Boolean = false

    fun chooseDeliveryMethod(gift: Gift?, destination: Destination?) {
        if (gift != null) {
            if (gift.isDigital) {
                val code = DeliveryManagerHelper.codeFor(DeliveryManagerHelper.EMAIL)
                if (code != null) {
                    ledger.record(gift, code)
                }
            }
            if (destination != null) {
                if (destination.distanceKm <= DeliveryManagerHelper.NEAR_LIMIT_KM) {
                    if (DeliveryManagerHelper.isHeavy(gift)) {
                        ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH))
                    } else {
                        ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.CLASSIC_SLEIGH))
                    }
                }
                if (DeliveryManagerHelper.isWater(destination)) {
                    ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH))
                }
            } else {
                if (!gift.isDigital) {
                    if (verbose) {
                        println("No destination for " + gift.id + ", skipped")
                    }
                    return
                }
            }
            ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_TRUCK))
        }
    }
}
