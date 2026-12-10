package christmastown.payroll

final class WorkCalendar private (weeklyLimit: Double):

  def hoursWorked(elf: Elf): Double = math.min(elf.loggedHours, weeklyLimit)

object WorkCalendar:

  def standard(): WorkCalendar = WorkCalendar(40)

  def peak(): WorkCalendar = WorkCalendar(48)

  def workshop(): WorkCalendar = WorkCalendar(Double.MaxValue)
