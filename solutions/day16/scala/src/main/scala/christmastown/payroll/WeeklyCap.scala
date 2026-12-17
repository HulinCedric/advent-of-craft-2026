package christmastown.payroll

object WeeklyCap:

  val Hours: Double = 48

  def refusalFor(elf: Elf): Option[Payout] =
    Option.when(elf.loggedHours > Hours)(Payout.Refused(s"Timesheet above weekly cap for ${elf.id}"))
