package com.christmastown.quota

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> {
    val under = mutableListOf<String>()
    for (a in adjustments)
        if (a.units < 50) under.add(a.workshop)
    return under.sorted()
}
