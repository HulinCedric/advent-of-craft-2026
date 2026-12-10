package christmastown.payroll

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
class OvertimePayrun extends Payrun:

  private val calculator = PayCalculator()

  override def pay(elf: Elf, week: Week): Pay =
    calculator.computePay(elf, week, true, elf.worksNights, false)
