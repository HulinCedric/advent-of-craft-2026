package com.christmastown.payroll

/** Regular weekly run for the day-shift elves. */
class StandardPayrun : Payrun {

    private val calculator = PayCalculator()

    override fun pay(elf: Elf, week: Week): Pay = calculator.computePay(elf, week, false, false, false)
}
