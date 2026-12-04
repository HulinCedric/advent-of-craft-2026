package com.christmastown.quota

fun workshopsUnderQuota(adjustments: List<Adjustment>): List<String> {
    return adjustments
        .filter { adjustment -> adjustment.units < 50 }
        .map { adjustment -> adjustment.workshop }
        .sorted()
}
