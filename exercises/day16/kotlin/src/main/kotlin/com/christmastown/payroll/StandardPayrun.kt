package com.christmastown.payroll

/** Regular weekly run for the day-shift elves. */
class StandardPayrun : Payrun {

    override fun pay(elf: Elf, week: Week): Pay {
        Contract.check(elf)

        if (OnCallPay.canApplyTo(elf, week)) {
            val multiplier = if (elf.worksNights) NIGHT_ON_CALL_MULTIPLIER else DAY_ON_CALL_MULTIPLIER
            val amount = elf.loggedHours * elf.baseRate * multiplier
            return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "ON-CALL")
        }

        WeeklyCap.check(elf)

        val hours = minOf(elf.loggedHours, HOURS_PER_WEEK)
        val amount = hours * elf.baseRate
        return Pay(elf.id, week, Math.round(amount * 100.0) / 100.0, "REG")
    }

    private companion object {
        const val HOURS_PER_WEEK = 40.0
        const val DAY_ON_CALL_MULTIPLIER = 2.0
        const val NIGHT_ON_CALL_MULTIPLIER = 3.0
    }
}
