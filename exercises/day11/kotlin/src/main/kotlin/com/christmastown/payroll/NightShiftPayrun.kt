package com.christmastown.payroll

/** Weekly run for the elves working nights, outside the peak season. */
class NightShiftPayrun : Payrun {

    private val calculator = PayCalculator()

    override fun pay(elf: Elf, week: Week): Pay = calculator.computePay(elf, week, false, true, false)
}
