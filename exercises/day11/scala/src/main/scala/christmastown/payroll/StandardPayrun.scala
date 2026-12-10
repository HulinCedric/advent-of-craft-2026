package christmastown.payroll

/** Regular weekly run for the day-shift elves. */
class StandardPayrun extends Payrun:

  private val calculator = PayCalculator()

  override def pay(elf: Elf, week: Week): Pay =
    calculator.computePay(elf, week, false, false, false)
