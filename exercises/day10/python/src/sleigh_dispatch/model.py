from dataclasses import dataclass
from enum import Enum


class Route(Enum):
    NORTH_ATLANTIC = "north-atlantic"
    ARCTIC_CIRCLE = "arctic-circle"
    SOUTH_PACIFIC = "south-pacific"


@dataclass(frozen=True)
class Sleigh:
    call_sign: str
    load_kg: int
    reindeer: int
    route: Route


@dataclass(frozen=True)
class Forecast:
    stormy: bool
    foggy: bool

    @classmethod
    def clear(cls) -> "Forecast":
        return cls(stormy=False, foggy=False)

    @classmethod
    def storm(cls) -> "Forecast":
        return cls(stormy=True, foggy=False)

    @classmethod
    def fog(cls) -> "Forecast":
        return cls(stormy=False, foggy=True)
