package com.christmastown.payroll

internal object ChristmasSupplement {

    private const val PER_PAID_HOUR = 0.50
    private const val ON_FIRST_PAID_HOURS = 20.0

    fun forHours(paidHours: Double, week: Week): Double =
        if (week.hasChristmasEve()) PER_PAID_HOUR * minOf(paidHours, ON_FIRST_PAID_HOURS) else 0.0
}
