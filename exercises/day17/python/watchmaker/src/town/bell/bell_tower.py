from datetime import datetime

from town.bell.peal import Peal
from town.desk.roster import Roster
from town.history.alarm import Alarm
from town.history.escalation import Escalation
from town.history.level import Level
from town.registry.settings import Settings
from town.registry.station_registry import StationRegistry
from town.station import Station

CALLSIGN = "BELL"


class BellTower:
    def __init__(self, roster: Roster, escalation: Escalation, registry: StationRegistry, settings: Settings):
        self._roster = roster
        self._escalation = escalation
        self._registry = registry
        self._tower = settings.text("bell.tower")
        self._rounds = settings.number("bell.rounds")

    def rings(self, alarm: Alarm, at: datetime) -> bool:
        if alarm.level is not Level.RED:
            return False
        return self._roster.desk_empty() or self._escalation.due(alarm, at)

    def peal_for(self, station: Station) -> Peal:
        return Peal(self._tower, self._registry.profile(station).peal, self._rounds)
