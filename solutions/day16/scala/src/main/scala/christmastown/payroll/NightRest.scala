package christmastown.payroll

object NightRest:

  private val MinimumRestHours = 8.0

  def refusalFor(elf: Elf, week: Week): Option[Payout] =
    Option.when(week.hasChristmasEve && elf.worksNights && elf.restHours < MinimumRestHours)(
      Payout.Refused(s"Not enough night rest for ${elf.id}")
    )
