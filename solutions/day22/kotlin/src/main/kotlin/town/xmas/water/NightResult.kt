package town.xmas.water

data class NightResult(val deliveries: Map<Consumer, Int>, val remainingLitres: Int) {

    val totalDelivered: Int
        get() = deliveries.values.sum()

    fun delivered(consumer: Consumer): Int = deliveries[consumer] ?: 0
}
