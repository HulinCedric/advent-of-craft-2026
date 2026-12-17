package com.christmastown.payroll

internal object RegularRun {

    fun payoutFor(elf: Elf, week: Week, regularPay: (Elf, Week) -> Pay): Payout =
        EveryRun.payoutFor(elf, week)
            ?: NightRest.refusalFor(elf, week)
            ?: WeeklyCap.refusalFor(elf)
            ?: Payout.Paid(regularPay(elf, week))
}
