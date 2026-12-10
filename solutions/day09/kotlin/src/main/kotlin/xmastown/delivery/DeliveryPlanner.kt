package xmastown.delivery

class DeliveryPlanner(private val ledger: DeliveryLedger) {

    var verbose: Boolean = false

    fun chooseDeliveryMethod(gift: Gift?, destination: Destination?) {
        if (gift == null) return
        recordCouriers(gift, destination)
        reportWhenSkipped(gift, destination)
    }

    private fun recordCouriers(gift: Gift, destination: Destination?) {
        COURIERS
            .filter { it.carries(gift, destination) }
            .forEach { ledger.record(gift, it.ledgerCode) }
    }

    private fun reportWhenSkipped(gift: Gift, destination: Destination?) {
        if (verbose && !Courier.MAGIC_TRUCK.carries(gift, destination)) {
            println("No destination for " + gift.id + ", skipped")
        }
    }

    private companion object {
        val COURIERS = listOf(
            Courier.EMAIL,
            Courier.DRONE,
            Courier.CLASSIC_SLEIGH,
            Courier.MAGIC_SLEIGH_FOR_HEAVY_GIFTS,
            Courier.MAGIC_SLEIGH_ACROSS_WATER,
            Courier.MAGIC_TRUCK,
        )
    }
}
