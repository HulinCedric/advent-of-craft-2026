package com.christmastown.payroll

internal object WeeklyCap {

    const val HOURS = 48.0

    fun refusalFor(elf: Elf): Payout? =
        if (elf.loggedHours > HOURS) Payout.Refused("Timesheet above weekly cap for ${elf.id}") else null
}
