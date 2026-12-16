from datetime import datetime

from town.history.level import Level
from town.history.signature import Signature
from town.station import Station


class Alarm:
    def __init__(self, station: Station, level: Level, opened_at: datetime):
        self.station = station
        self.level = level
        self.opened_at = opened_at
        self.red_since: datetime | None = opened_at if level is Level.RED else None
        self.signature: Signature | None = None
        self.closed_at: datetime | None = None

    def raise_to(self, incoming: Level, at: datetime) -> None:
        if self.level is Level.YELLOW and incoming is Level.RED:
            self.level = Level.RED
            self.red_since = at
            self.signature = None

    def sign(self, signature: Signature) -> None:
        self.signature = signature

    def close(self, at: datetime) -> None:
        self.closed_at = at

    def is_open(self) -> bool:
        return self.closed_at is None

    def is_signed(self, now: datetime) -> bool:
        return self.signature is not None and self.signature.holds(now)

    def never_signed(self) -> bool:
        return self.signature is None
