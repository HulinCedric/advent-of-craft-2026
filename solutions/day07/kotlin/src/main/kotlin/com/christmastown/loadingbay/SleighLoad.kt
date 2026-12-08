package com.christmastown.loadingbay

object SleighLoad {

    const val LIMIT_PER_REINDEER_KG = 100.0

    internal fun totalWeight(gifts: List<Gift>): Double = gifts.sumOf { it.kg }

    internal fun isOverloaded(totalKg: Double, reindeerCount: Int): Boolean =
        totalKg > LIMIT_PER_REINDEER_KG * reindeerCount

    internal fun printLoad(gifts: List<Gift>, reindeerCount: Int) {
        gifts.forEach { println(it.name + " " + it.kg + "kg") }

        val total = totalWeight(gifts)

        val verdict = if (isOverloaded(total, reindeerCount)) "OVERLOAD" else "OK $total"

        println(verdict)
    }
}
