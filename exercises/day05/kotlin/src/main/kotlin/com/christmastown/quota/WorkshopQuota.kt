package com.christmastown.quota

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> {
    return adjustments
        .groupBy { adjustment -> adjustment.workshop }
        .mapValues { (_, adjustments) -> adjustments.sumOf { it.units } }
        .filter { (_, total) -> total < 50 }
        .map { (workshop, _) -> workshop }
        .sorted()
}
