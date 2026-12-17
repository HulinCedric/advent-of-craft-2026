package com.christmastown.payroll

internal object Contract {

    fun refusalFor(elf: Elf): Payout? =
        if (elf.baseRate <= 0) Payout.Refused("No valid contract for ${elf.id}") else null
}
