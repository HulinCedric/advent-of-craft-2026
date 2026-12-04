package com.christmastown.quota

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> {
    return adjustments
        .groupBy { adjustment -> adjustment.workshop }
        .mapValues { adjustment -> adjustment.value.sumOf { it.units } }
        .filter { adjustment -> adjustment.value < 50 }
        .map { adjustment -> adjustment.key }
        .sorted()
}
