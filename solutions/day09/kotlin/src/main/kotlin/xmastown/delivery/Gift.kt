package xmastown.delivery

data class Gift(val id: String, val name: String, val weightInGrams: Int, val isDigital: Boolean) {

    val fitsAClassicSleigh: Boolean get() = weightInGrams <= CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS

    val fitsADrone: Boolean get() = !isDigital && weightInGrams < DRONE_WEIGHT_LIMIT_IN_GRAMS

    companion object {
        const val CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS = 30_000
        const val DRONE_WEIGHT_LIMIT_IN_GRAMS = 1_000
    }
}
