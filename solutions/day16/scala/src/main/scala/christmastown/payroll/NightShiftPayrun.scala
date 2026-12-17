package christmastown.payroll

/** Weekly run for the elves working nights. */
class NightShiftPayrun extends Payrun:

  private val HoursPerWeek = 40.0
  private val NightDifferential = 0.8

  override def payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, regularPay)

  private def regularPay(elf: Elf, week: Week): Pay =
    val hours = math.min(elf.loggedHours, HoursPerWeek)
    val rate = elf.baseRate + NightDifferential
    val amount = hours * rate + ChristmasSupplement.forHours(hours, week)
    Pay(elf.id, week, amount, "REG")
