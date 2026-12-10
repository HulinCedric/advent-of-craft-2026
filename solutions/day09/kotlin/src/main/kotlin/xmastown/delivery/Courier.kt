package xmastown.delivery

enum class Courier(val ledgerCode: String) {

    EMAIL("EML") {
        override fun carries(gift: Gift, destination: Destination?) = gift.isDigital
    },
    DRONE("DRN") {
        override fun carries(gift: Gift, destination: Destination?) =
            destination?.isNearForDeliveries == true && gift.fitsADrone
    },
    CLASSIC_SLEIGH("SLG") {
        override fun carries(gift: Gift, destination: Destination?) =
            destination?.isNearForDeliveries == true && gift.fitsAClassicSleigh && !gift.fitsADrone
    },
    MAGIC_SLEIGH_FOR_HEAVY_GIFTS("SLG_MAGIC") {
        override fun carries(gift: Gift, destination: Destination?) =
            destination?.isNearForDeliveries == true && !gift.fitsAClassicSleigh
    },
    MAGIC_SLEIGH_ACROSS_WATER("SLG_MAGIC") {
        override fun carries(gift: Gift, destination: Destination?) = destination?.crossesWater == true
    },
    MAGIC_TRUCK("TRK_MAGIC") {
        override fun carries(gift: Gift, destination: Destination?) = gift.isDigital || destination != null
    };

    abstract fun carries(gift: Gift, destination: Destination?): Boolean
}
