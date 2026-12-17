package christmastown.payroll

object Contract:

  def refusalFor(elf: Elf): Option[Payout] =
    Option.when(elf.baseRate <= 0)(Payout.Refused(s"No valid contract for ${elf.id}"))
