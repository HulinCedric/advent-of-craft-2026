from dataclasses import dataclass
from datetime import datetime
from uuid import UUID


@dataclass(frozen=True)
class Station:
    id: UUID
    name: str


@dataclass(frozen=True)
class Measurement:
    station_id: UUID
    pressure: float
    recorded_at: datetime


@dataclass(frozen=True)
class StationHealth:
    station_name: str
    pressure: float
    recorded_at: datetime | None
