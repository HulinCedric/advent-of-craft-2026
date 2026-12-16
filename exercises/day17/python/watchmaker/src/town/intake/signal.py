from dataclasses import dataclass
from datetime import datetime
from enum import Enum

from town.station import Station


class Kind(Enum):
    WATCH = "WATCH"
    TRIP = "TRIP"
    CLEAR = "CLEAR"


@dataclass(frozen=True)
class Signal:
    at: datetime
    station: Station
    kind: Kind
