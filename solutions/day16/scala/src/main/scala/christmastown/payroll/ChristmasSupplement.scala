package christmastown.payroll

object ChristmasSupplement:

  private val PerPaidHour = 0.50
  private val OnFirstPaidHours = 20.0

  def forHours(paidHours: Double, week: Week): Double =
    if week.hasChristmasEve then PerPaidHour * math.min(paidHours, OnFirstPaidHours) else 0.0
