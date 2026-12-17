package christmastown.payroll

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
class OvertimePayrun extends Payrun:

  private val DayMultiplier = 1.5
  private val NightMultiplier = 2.0

  override def payoutFor(elf: Elf, week: Week): Payout =
    EveryRun.payoutFor(elf, week)
      .getOrElse(Payout.Paid(overtimePay(elf, week)))

  private def overtimePay(elf: Elf, week: Week): Pay =
    val rate = elf.baseRate * (if elf.worksNights then NightMultiplier else DayMultiplier)
    Pay(elf.id, week, elf.loggedHours * rate, "OT")
