package com.christmastown.payroll

interface Payrun {
    fun payoutFor(elf: Elf, week: Week): Payout
}
