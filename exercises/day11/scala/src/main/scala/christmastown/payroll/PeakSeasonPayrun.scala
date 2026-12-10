package christmastown.payroll

/** Weekly run during the peak season (November and December). */
class PeakSeasonPayrun extends Payrun:

  private val calculator = PayCalculator()

  override def pay(elf: Elf, week: Week): Pay =
    calculator.computePay(elf, week, false, elf.worksNights, true)
