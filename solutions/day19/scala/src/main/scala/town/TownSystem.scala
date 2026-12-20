package town

case class TownSystem(id: String, name: String, status: String)

object TownSystem:
  val all: Seq[TownSystem] = Seq(
    TownSystem("frost-reservoir", "Frost Reservoir", "restored"),
    TownSystem("payroll", "Payroll", "restored"),
    TownSystem("control-center", "Control Center", "in-progress"),
    TownSystem("water-network", "Water network", "in-progress"),
    TownSystem("factory", "Factory", "in-progress"),
    TownSystem("sleigh-dispatch", "Sleigh dispatch", "in-progress")
  )
