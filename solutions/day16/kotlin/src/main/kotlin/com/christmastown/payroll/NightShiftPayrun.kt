package com.christmastown.payroll

/** Weekly run for the elves working nights. */
class NightShiftPayrun : Payrun {

    override fun payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, ::regularPay)

    private fun regularPay(elf: Elf, week: Week): Pay {
        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        val rate = elf.baseRate + NIGHT_DIFFERENTIAL
        val amount = hours * rate + ChristmasSupplement.forHours(hours, week)
        return Pay(elf.id, week, amount, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 40.0
        const val NIGHT_DIFFERENTIAL = 0.8
    }
}
