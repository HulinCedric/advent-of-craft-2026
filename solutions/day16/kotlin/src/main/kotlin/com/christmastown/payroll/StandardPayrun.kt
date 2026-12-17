package com.christmastown.payroll

/** Regular weekly run. */
class StandardPayrun : Payrun {

    override fun payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, ::regularPay)

    private fun regularPay(elf: Elf, week: Week): Pay {
        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        val amount = hours * elf.baseRate + ChristmasSupplement.forHours(hours, week)
        return Pay(elf.id, week, amount, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 40.0
    }
}
