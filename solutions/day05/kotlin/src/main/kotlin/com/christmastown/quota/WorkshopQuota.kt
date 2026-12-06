package com.christmastown.quota

private const val QUOTA = 50

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> =
    adjustments
        .groupBy { it.workshop }
        .mapValues { (_, list) -> list.sumOf { it.units } }
        .filterValues { it < QUOTA }
        .keys
        .sorted()
