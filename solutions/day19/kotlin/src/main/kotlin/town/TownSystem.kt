package town

data class TownSystem(val id: String, val name: String, val status: String)

val townSystems = listOf(
    TownSystem("frost-reservoir", "Frost Reservoir", "restored"),
    TownSystem("payroll", "Payroll", "restored"),
    TownSystem("control-center", "Control Center", "in-progress"),
    TownSystem("water-network", "Water network", "in-progress"),
    TownSystem("factory", "Factory", "in-progress"),
    TownSystem("sleigh-dispatch", "Sleigh dispatch", "in-progress"),
)
