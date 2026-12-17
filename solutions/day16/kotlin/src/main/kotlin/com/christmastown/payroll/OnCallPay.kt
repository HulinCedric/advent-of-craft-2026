package com.christmastown.payroll

internal object OnCallPay {

    private const val MINIMUM_REST_HOURS = 11.0
    private const val DAY_MULTIPLIER = 2.0
    private const val NIGHT_MULTIPLIER = 3.0

    fun payoutFor(elf: Elf, week: Week): Payout? {
        if (!(elf.onCall && week.hasChristmasEve())) {
            return null
        }
        if (elf.restHours < MINIMUM_REST_HOURS) {
            return Payout.Refused("Not enough rest for ${elf.id}")
        }
        return Payout.Paid(onCall(elf, week))
    }

    private fun onCall(elf: Elf, week: Week): Pay {
        val multiplier = if (elf.worksNights) NIGHT_MULTIPLIER else DAY_MULTIPLIER
        return Pay(elf.id, week, elf.loggedHours * elf.baseRate * multiplier, "ON-CALL")
    }
}
