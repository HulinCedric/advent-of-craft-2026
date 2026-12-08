package xmastown.delivery

object DeliveryManagerHelper {

    const val EMAIL = "EMAIL"
    const val CLASSIC_SLEIGH = "CLASSIC_SLEIGH"
    const val MAGIC_SLEIGH = "MAGIC_SLEIGH"
    const val MAGIC_TRUCK = "MAGIC_TRUCK"

    const val NEAR_LIMIT_KM = 500
    const val MAX_CLASSIC_SLEIGH_WEIGHT = 30000

    // Converts a delivery mode into its short code
    fun codeFor(mode: String?): String? {
        if (mode == null) {
            return null
        }
        when (mode) {
            EMAIL -> return "EML"
            CLASSIC_SLEIGH -> return "SLG"
            MAGIC_SLEIGH -> return "SLG_MAGIC"
            MAGIC_TRUCK -> return "TRK_MAGIC"
            else -> return null
        }
    }

    fun isHeavy(gift: Gift): Boolean {
        return gift.weightInGrams > MAX_CLASSIC_SLEIGH_WEIGHT
    }

    fun isWater(destination: Destination): Boolean {
        return destination.crossesSea || destination.crossesOcean
    }
}
