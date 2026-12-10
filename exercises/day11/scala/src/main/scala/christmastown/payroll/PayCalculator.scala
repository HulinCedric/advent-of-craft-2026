package christmastown.payroll

class PayCalculator:

  private val WeeklyCap = 48.0

  def computePay(e: Elf, w: Week, overtime: Boolean, nightShift: Boolean, seasonal: Boolean): Pay =
    checkContract(e)
    if !overtime then checkWeeklyCap(e)
    val cal =
      if overtime then WorkCalendar.workshop()
      else if seasonal then WorkCalendar.peak()
      else WorkCalendar.standard()
    val hours = cal.hoursWorked(e)
    var rate = e.baseRate
    if overtime then rate *= (if nightShift then 2.0 else 1.5)
    if seasonal && !overtime then rate *= 1.1
    if nightShift && !overtime then rate += 0.8
    Pay(e.id, w, round(hours * rate), if overtime then "OT" else "REG")

  private def checkContract(e: Elf): Unit =
    if e.baseRate <= 0 then throw IllegalArgumentException(s"No valid contract for ${e.id}")

  private def checkWeeklyCap(e: Elf): Unit =
    if e.loggedHours > WeeklyCap then throw IllegalStateException(s"Timesheet above weekly cap for ${e.id}")

  private def round(amount: Double): Double = math.round(amount * 100.0) / 100.0
