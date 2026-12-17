package christmastown.payroll

object OnCallPay:

  private val MinimumRestHours = 11.0
  private val DayMultiplier = 2.0
  private val NightMultiplier = 3.0

  def payoutFor(elf: Elf, week: Week): Option[Payout] =
    if !(elf.onCall && week.hasChristmasEve) then None
    else if elf.restHours < MinimumRestHours then Some(Payout.Refused(s"Not enough rest for ${elf.id}"))
    else Some(Payout.Paid(onCall(elf, week)))

  private def onCall(elf: Elf, week: Week): Pay =
    val multiplier = if elf.worksNights then NightMultiplier else DayMultiplier
    Pay(elf.id, week, elf.loggedHours * elf.baseRate * multiplier, "ON-CALL")
