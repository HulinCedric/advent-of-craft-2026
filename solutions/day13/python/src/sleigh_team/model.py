from dataclasses import dataclass, field
from datetime import datetime, timedelta


@dataclass(frozen=True)
class Flight:
    start: datetime
    end: datetime

    def time_within(self, start: datetime, end: datetime) -> timedelta:
        overlap_start = max(self.start, start)
        overlap_end = min(self.end, end)
        return max(overlap_end - overlap_start, timedelta(0))


@dataclass(frozen=True)
class Reindeer:
    name: str
    healthy: bool
    flights: list[Flight] = field(default_factory=list)
