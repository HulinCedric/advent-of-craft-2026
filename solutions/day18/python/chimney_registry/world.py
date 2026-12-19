# The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
# Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
from collections.abc import Callable
from dataclasses import dataclass, replace

SEED = 20261224
HOUSES = 200_000

CITIES = [
    "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork",
]

STREETS = [
    "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
    "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
    "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
    "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
    "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
    "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close",
]

FLUES = ["A", "B", "C"]


@dataclass(frozen=True)
class ChimneyRow:
    id: int
    address: str
    flue: str
    status: str
    surveyed_in: int


@dataclass(frozen=True)
class RoofStop:
    route: str
    seq: int
    address: str
    flue: str


@dataclass(frozen=True)
class World:
    chimneys: list[ChimneyRow]
    stops: list[RoofStop]


_MASK = 0xFFFFFFFF


def _imul(a: int, b: int) -> int:
    return (a * b) & _MASK


# mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
def mulberry32(seed: int) -> Callable[[], float]:
    a = seed & _MASK

    def next_random() -> float:
        nonlocal a
        a = (a + 0x6D2B79F5) & _MASK
        t = a
        t = _imul(t ^ (t >> 15), t | 1)
        t ^= (t + _imul(t ^ (t >> 7), t | 61)) & _MASK
        return ((t ^ (t >> 14)) & _MASK) / 4294967296

    return next_random


def build_world() -> World:
    random = mulberry32(SEED)
    chimneys: list[ChimneyRow] = []
    double_import: list[ChimneyRow] = []
    stops: list[RoofStop] = []
    seq_by_route: dict[str, int] = {}

    for house in range(HOUSES):
        city = CITIES[house % len(CITIES)]
        street = STREETS[(house // len(CITIES)) % len(STREETS)]
        number = house // (len(CITIES) * len(STREETS)) + 1
        address = f"{number} {street}, {city}"

        r = random()
        flue_count = 2 if r < 0.008 else 3 if r < 0.01 else 1

        for f in range(flue_count):
            flue = FLUES[f]
            status = "BRICKED" if random() < 0.2 else "ACTIVE"
            surveyed_in = 1990 + int(random() * 35)
            chimneys.append(ChimneyRow(len(chimneys) + 1, address, flue, status, surveyed_in))

            if random() < 0.006:
                double_import.append(ChimneyRow(0, address, flue, status, 2009))

            seq = seq_by_route.get(city, 0) + 1
            seq_by_route[city] = seq
            stops.append(RoofStop(city, seq, address, flue))

    for row in double_import:
        chimneys.append(replace(row, id=len(chimneys) + 1))

    return World(chimneys, stops)
