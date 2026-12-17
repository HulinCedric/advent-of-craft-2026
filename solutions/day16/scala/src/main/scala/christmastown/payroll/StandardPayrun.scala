package christmastown.payroll

/** Regular weekly run. */
class StandardPayrun extends Payrun:

  private val HoursPerWeek = 40.0

  override def payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, regularPay)

  private def regularPay(elf: Elf, week: Week): Pay =
    val hours = math.min(elf.loggedHours, HoursPerWeek)
    val amount = hours * elf.baseRate + ChristmasSupplement.forHours(hours, week)
    Pay(elf.id, week, amount, "REG")
