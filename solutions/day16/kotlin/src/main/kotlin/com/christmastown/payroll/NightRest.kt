package com.christmastown.payroll

internal object NightRest {

    private const val MINIMUM_REST_HOURS = 8.0

    fun refusalFor(elf: Elf, week: Week): Payout? =
        if (week.hasChristmasEve() && elf.worksNights && elf.restHours < MINIMUM_REST_HOURS) {
            Payout.Refused("Not enough night rest for ${elf.id}")
        } else {
            null
        }
}
