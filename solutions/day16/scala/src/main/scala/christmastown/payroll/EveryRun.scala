package christmastown.payroll

object EveryRun:

  def payoutFor(elf: Elf, week: Week): Option[Payout] =
    Contract.refusalFor(elf)
      .orElse(OnCallPay.payoutFor(elf, week))
