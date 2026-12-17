package com.christmastown.payroll

/** Weekly run during the peak season (November and December). */
class PeakSeasonPayrun : Payrun {

    override fun payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, ::regularPay)

    private fun regularPay(elf: Elf, week: Week): Pay {
        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        var rate = elf.baseRate * SEASONAL_BONUS
        if (elf.worksNights) {
            rate += NIGHT_DIFFERENTIAL
        }
        val amount = hours * rate + ChristmasSupplement.forHours(hours, week)
        return Pay(elf.id, week, amount, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 48.0
        const val SEASONAL_BONUS = 1.1
        const val NIGHT_DIFFERENTIAL = 0.8
    }
}
