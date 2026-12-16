from datetime import datetime

from town.intake.signal import Signal
from town.registry.station_registry import StationRegistry
from town.station import Station


class ContactLog:
    def __init__(self, registry: StationRegistry):
        self._registry = registry
        self._readings: dict[Station, datetime] = {}

    def record(self, signal: Signal) -> bool:
        first = self._readings.get(signal.station)
        self._readings[signal.station] = signal.at
        window = self._registry.profile(signal.station).intake
        if first is None or signal.at > first + window:
            return False
        self.reset(signal.station)
        return True

    def reset(self, station: Station) -> None:
        self._readings.pop(station, None)
