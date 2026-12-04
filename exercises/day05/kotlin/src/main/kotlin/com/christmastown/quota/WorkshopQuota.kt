package com.christmastown.quota

private const val QUOTA = 50

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> =
    adjustments
        .totalUnitsByWorkshop()
        .filterValues { it.isUnderQuota() }
        .workshops
        .sorted()

private fun List<Adjustment>.totalUnitsByWorkshop(): Map<String, Int> =
    groupBy { it.workshop }
        .mapValues { (_, adjustments) -> adjustments.sumOf { it.units } }

private fun Int.isUnderQuota() = this < QUOTA

private val Map<String, Int>.workshops: Set<String> get() = keys
