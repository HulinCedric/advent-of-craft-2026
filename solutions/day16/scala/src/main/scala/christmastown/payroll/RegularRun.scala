package christmastown.payroll

object RegularRun:

  def payoutFor(elf: Elf, week: Week, regularPay: (Elf, Week) => Pay): Payout =
    EveryRun.payoutFor(elf, week)
      .orElse(NightRest.refusalFor(elf, week))
      .orElse(WeeklyCap.refusalFor(elf))
      .getOrElse(Payout.Paid(regularPay(elf, week)))
