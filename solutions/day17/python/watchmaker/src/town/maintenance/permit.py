from dataclasses import dataclass
from datetime import datetime

from town.station import Station


@dataclass(frozen=True)
class Permit:
    station: Station
    issued: datetime
    expires: datetime

    def valid(self, at: datetime) -> bool:
        return at < self.expires
