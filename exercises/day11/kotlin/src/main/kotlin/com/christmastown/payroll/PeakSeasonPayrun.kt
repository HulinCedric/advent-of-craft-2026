package com.christmastown.payroll

/** Weekly run during the peak season (November and December). */
class PeakSeasonPayrun : Payrun {

    private val calculator = PayCalculator()

    override fun pay(elf: Elf, week: Week): Pay = calculator.computePay(elf, week, false, elf.worksNights, true)
}
