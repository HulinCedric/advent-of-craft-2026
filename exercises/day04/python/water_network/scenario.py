from datetime import UTC, datetime
from uuid import UUID

from .models import Measurement, Station


def create_scenario(station_count: int) -> tuple[list[Station], dict[UUID, Measurement]]:
    if station_count < 0:
        raise ValueError("station_count must be non-negative")
    stations = [
        Station(UUID(f"00000000-0000-0000-0000-{number:012d}"), f"Station {number}")
        for number in range(1, station_count + 1)
    ]
    recorded_at = datetime(2026, 12, 24, 8, tzinfo=UTC)
    return stations, {
        station.id: Measurement(station.id, 4.2, recorded_at) for station in stations
    }
