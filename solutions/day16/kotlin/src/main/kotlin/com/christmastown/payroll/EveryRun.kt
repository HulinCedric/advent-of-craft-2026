package com.christmastown.payroll

internal object EveryRun {

    fun payoutFor(elf: Elf, week: Week): Payout? =
        Contract.refusalFor(elf)
            ?: OnCallPay.payoutFor(elf, week)
}
