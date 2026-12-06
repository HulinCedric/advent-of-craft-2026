package com.christmastown.loadingbay

object SleighLoad {

    internal fun printLoad(gifts: List<Gift>) {
        var total = 0.0
        for (g in gifts) {
            total += g.kg
            println(g.name + " " + g.kg + "kg")
        }
        if (total > 500) {
            println("OVERLOAD")
        } else {
            println("OK " + total)
        }
    }
}
