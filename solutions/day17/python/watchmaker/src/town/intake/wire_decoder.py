import re
from datetime import datetime

from town.intake.signal import Kind, Signal
from town.registry.station_registry import StationRegistry

_KINDS = {"W": Kind.WATCH, "T": Kind.TRIP, "C": Kind.CLEAR}


class WireDecoder:
    def __init__(self, registry: StationRegistry):
        self._registry = registry

    def decode(self, at: datetime, wire: str) -> Signal | None:
        parts = re.split(r"[-/ ]", wire.strip())
        if len(parts) != 2 or parts[1] not in _KINDS:
            return None
        station = self._registry.by_code(parts[0])
        return Signal(at, station, _KINDS[parts[1]]) if station is not None else None
