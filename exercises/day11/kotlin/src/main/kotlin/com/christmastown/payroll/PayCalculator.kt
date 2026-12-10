package com.christmastown.payroll

class PayCalculator {

    fun computePay(e: Elf, w: Week, overtime: Boolean, nightShift: Boolean, seasonal: Boolean): Pay {
        checkContract(e)
        if (!overtime) {
            checkWeeklyCap(e)
        }
        val cal = if (overtime) {
            WorkCalendar.workshop()
        } else if (seasonal) {
            WorkCalendar.peak()
        } else {
            WorkCalendar.standard()
        }
        val hours = cal.hoursWorked(e)
        var rate = e.baseRate
        if (overtime) {
            rate *= if (nightShift) 2.0 else 1.5
        }
        if (seasonal && !overtime) {
            rate *= 1.1
        }
        if (nightShift && !overtime) {
            rate += 0.8
        }
        return Pay(e.id, w, round(hours * rate), if (overtime) "OT" else "REG")
    }

    private fun checkContract(e: Elf) {
        if (e.baseRate <= 0) {
            throw IllegalArgumentException("No valid contract for ${e.id}")
        }
    }

    private fun checkWeeklyCap(e: Elf) {
        if (e.loggedHours > WEEKLY_CAP) {
            throw IllegalStateException("Timesheet above weekly cap for ${e.id}")
        }
    }

    private fun round(amount: Double): Double = Math.round(amount * 100.0) / 100.0

    private companion object {
        const val WEEKLY_CAP = 48.0
    }
}
