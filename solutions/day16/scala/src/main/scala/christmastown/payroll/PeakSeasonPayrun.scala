package christmastown.payroll

/** Weekly run during the peak season (November and December). */
class PeakSeasonPayrun extends Payrun:

  private val HoursPerWeek = 48.0
  private val SeasonalBonus = 1.1
  private val NightDifferential = 0.8

  override def payoutFor(elf: Elf, week: Week): Payout = RegularRun.payoutFor(elf, week, regularPay)

  private def regularPay(elf: Elf, week: Week): Pay =
    val hours = math.min(elf.loggedHours, HoursPerWeek)
    var rate = elf.baseRate * SeasonalBonus
    if elf.worksNights then rate += NightDifferential
    val amount = hours * rate + ChristmasSupplement.forHours(hours, week)
    Pay(elf.id, week, amount, "REG")
