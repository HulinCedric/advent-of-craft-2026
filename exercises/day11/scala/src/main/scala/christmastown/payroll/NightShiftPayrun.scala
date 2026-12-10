package christmastown.payroll

/** Weekly run for the elves working nights, outside the peak season. */
class NightShiftPayrun extends Payrun:

  private val calculator = PayCalculator()

  override def pay(elf: Elf, week: Week): Pay =
    calculator.computePay(elf, week, false, true, false)
