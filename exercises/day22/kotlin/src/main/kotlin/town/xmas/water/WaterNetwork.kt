package town.xmas.water

/** What a consumer's meter recorded last night, in litres. */
data class Reading(val consumer: Consumer, val litres: Int)

data class WaterNetwork(val reservoirLitres: Int, val readings: List<Reading>) {

    fun lastNight(consumer: Consumer): Int =
        readings.filter { it.consumer == consumer }.sumOf { it.litres }
}
