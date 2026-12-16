import re
from dataclasses import dataclass
from datetime import UTC, date, datetime

from town.archive.entry import Entry, stamp
from town.control_room import ControlRoom
from town.station import Station


@dataclass(frozen=True)
class Report:
    id: str
    station: Station
    events: list[Entry]
    observation: datetime

    @staticmethod
    def parse(line: str) -> "Report":
        fields = re.split(r"\s*\|\s*", line.strip())
        if len(fields) != 4:
            raise ValueError("Expected date | station | events | observation")
        day = date.fromisoformat(fields[0])
        events = [Entry.parse(day, event) for event in fields[2].split(",")]
        return Report(fields[0], Station.named(fields[1]), events, stamp(day, fields[3]))

    def run(self) -> ControlRoom:
        room = ControlRoom()
        last = datetime.min.replace(tzinfo=UTC)
        for event in self.events:
            if event.at < last or event.at > self.observation:
                raise ValueError(f"{self.id}: check event order and observation time")
            room.accept(event.at, event.action, event.subject)
            last = event.at
        return room

    def replay(self) -> str:
        return next((tile.label for tile in self.run().screen(self.observation)
                     if tile.station is self.station), "DARK")
