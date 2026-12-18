from dataclasses import dataclass


@dataclass(frozen=True)
class TownSystem:
    id: str
    name: str
    status: str


SYSTEMS = [
    TownSystem("frost-reservoir", "Frost Reservoir", "restored"),
    TownSystem("payroll", "Payroll", "restored"),
    TownSystem("control-center", "Control Center", "in-progress"),
    TownSystem("water-network", "Water network", "in-progress"),
    TownSystem("factory", "Factory", "in-progress"),
    TownSystem("sleigh-dispatch", "Sleigh dispatch", "in-progress"),
]
