from dataclasses import dataclass
from datetime import timedelta

from town.station import Station


@dataclass(frozen=True)
class StationProfile:
    station: Station
    intake: timedelta
    hold: timedelta | None
    feeds: Station | None
    code: str
    peal: str
    since: int
