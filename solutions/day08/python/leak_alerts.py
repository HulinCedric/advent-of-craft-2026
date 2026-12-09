from collections.abc import Callable
from dataclasses import dataclass
from datetime import datetime
from time import sleep


@dataclass(frozen=True)
class Elf:
    name: str
    shift: int

    def is_on_night_shift(self) -> bool:
        return self.shift in (3, 4)


@dataclass(frozen=True)
class Reading:
    zone: str
    level: int


@dataclass(frozen=True)
class Alert:
    elf: str
    level: int
    at: datetime


ReadingStore = Callable[[], list[Reading]]
Pager = Callable[[str, Alert], None]


LOW_WATER_LEVEL = 12
PAGER_GAP_SECONDS = 0.2


class LeakAlerts:
    def __init__(self, readings: ReadingStore, pager: Pager, key: str, clock: Callable[[], datetime]):
        self.readings = readings
        self.pager = pager
        self.key = key
        self.clock = clock

    def alerts_for(self, zone: str, elves: list[Elf]) -> list[Alert]:
        low_levels = (r.level for r in self.readings() if r.zone == zone and r.level < LOW_WATER_LEVEL)
        lowest = min(low_levels, default=None)
        if lowest is None:
            return []
        return self._page_the_night_shift(elves, lowest)

    def _page_the_night_shift(self, elves: list[Elf], level: int) -> list[Alert]:
        paged = []
        for elf in elves:
            if not elf.is_on_night_shift():
                continue
            alert = Alert(elf.name, level, self.clock())
            try:
                self.pager(self.key, alert)
            except Exception:
                pass
            else:
                paged.append(alert)
            sleep(PAGER_GAP_SECONDS)
        return paged

    def night_coverage(self, elves: list[Elf]) -> int:
        return sum(elf.is_on_night_shift() for elf in elves)
