package com.christmastown.payroll

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
class OvertimePayrun : Payrun {

    override fun payoutFor(elf: Elf, week: Week): Payout =
        EveryRun.payoutFor(elf, week)
            ?: Payout.Paid(overtimePay(elf, week))

    private fun overtimePay(elf: Elf, week: Week): Pay {
        val rate = elf.baseRate * (if (elf.worksNights) NIGHT_MULTIPLIER else DAY_MULTIPLIER)
        return Pay(elf.id, week, elf.loggedHours * rate, "OT")
    }

    private companion object {
        const val DAY_MULTIPLIER = 1.5
        const val NIGHT_MULTIPLIER = 2.0
    }
}
