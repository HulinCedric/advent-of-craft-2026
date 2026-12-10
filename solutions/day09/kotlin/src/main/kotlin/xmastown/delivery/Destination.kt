package xmastown.delivery

data class Destination(val city: String, val distanceKm: Int, val crossesSea: Boolean, val crossesOcean: Boolean) {

    val isNearForDeliveries: Boolean get() = distanceKm <= NEAR_FOR_DELIVERIES_LIMIT_KM

    val crossesWater: Boolean get() = crossesSea || crossesOcean

    fun isNear(): Boolean {
        return distanceKm < 500
    }

    companion object {
        const val NEAR_FOR_DELIVERIES_LIMIT_KM = 500
    }
}
