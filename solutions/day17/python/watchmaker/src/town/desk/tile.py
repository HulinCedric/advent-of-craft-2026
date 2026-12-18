from dataclasses import dataclass

from town.history.level import Level
from town.station import Station


@dataclass(frozen=True)
class Tile:
    station: Station
    level: Level
    recipient: str

    @property
    def label(self) -> str:
        return f"{self.level.name}@{self.recipient}"
