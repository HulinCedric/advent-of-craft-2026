package christmastown.payroll

final case class Pay private (elfId: String, week: Week, amount: Double, kind: String)

object Pay:

  def apply(elfId: String, week: Week, amount: Double, kind: String): Pay =
    new Pay(elfId, week, math.round(amount * 100.0) / 100.0, kind)
