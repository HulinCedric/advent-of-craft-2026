from dataclasses import dataclass
from datetime import datetime, timedelta

STANDARD_HOLD = timedelta(minutes=15)


@dataclass(frozen=True)
class Signature:
    at: datetime
    hold: timedelta

    @property
    def until(self) -> datetime:
        return self.at + self.hold

    def holds(self, now: datetime) -> bool:
        return not now > self.until
