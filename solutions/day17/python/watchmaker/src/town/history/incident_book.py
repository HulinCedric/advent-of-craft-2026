from collections.abc import Callable
from datetime import datetime

from town.history.alarm import Alarm
from town.history.level import Level
from town.history.signature import STANDARD_HOLD, Signature
from town.registry.station_registry import StationRegistry
from town.station import Station


class IncidentBook:
    def __init__(self, registry: StationRegistry):
        self._registry = registry
        self._current: dict[Station, Alarm] = {}
        self._ledger: list[Alarm] = []
        self._openings: list[Callable[[Alarm], None]] = []

    def on_opening(self, listener: Callable[[Alarm], None]) -> None:
        self._openings.append(listener)

    def report(self, station: Station, level: Level, at: datetime) -> None:
        alarm = self._current.get(station)
        if alarm is None:
            alarm = Alarm(station, level, at)
            self._ledger.append(alarm)
            self._current[station] = alarm
            for listener in self._openings:
                listener(alarm)
        else:
            alarm.raise_to(level, at)

    def sign(self, station: Station, at: datetime) -> None:
        hold = self._registry.profile(station).hold or STANDARD_HOLD
        alarm = self.open(station)
        if alarm is not None:
            alarm.sign(Signature(at, hold))

    def close(self, station: Station, at: datetime) -> None:
        alarm = self._current.pop(station, None)
        if alarm is not None:
            alarm.close(at)

    def open(self, station: Station) -> Alarm | None:
        return self._current.get(station)

    def open_alarms(self) -> list[Alarm]:
        return [self._current[station] for station in Station if station in self._current]

    def ledger(self) -> list[Alarm]:
        return list(self._ledger)
