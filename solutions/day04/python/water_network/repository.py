from collections.abc import Collection
from time import sleep
from typing import Protocol
from uuid import UUID

from .models import Measurement, Station


class StationRepository(Protocol):
    def get_all(self) -> list[Station]: ...
    def get_latest_measurement(self, station_id: UUID) -> Measurement | None: ...
    def get_latest_measurements(self, station_ids: Collection[UUID]) -> dict[UUID, Measurement]: ...


class FakeStationRepository:
    def __init__(
        self, stations: list[Station], measurements: dict[UUID, Measurement],
        *, latency_seconds: float = 0,
    ):
        self._stations = stations
        self._measurements = measurements
        self._latency_seconds = latency_seconds
        self.reset_counters()

    def reset_counters(self) -> None:
        self.get_all_calls = 0
        self.single_measurement_calls = 0
        self.batch_measurement_calls = 0

    def _pause(self) -> None:
        if self._latency_seconds:
            sleep(self._latency_seconds)

    def get_all(self) -> list[Station]:
        self.get_all_calls += 1
        self._pause()
        return self._stations

    def get_latest_measurement(self, station_id: UUID) -> Measurement | None:
        self.single_measurement_calls += 1
        self._pause()
        return self._measurements.get(station_id)

    def get_latest_measurements(self, station_ids: Collection[UUID]) -> dict[UUID, Measurement]:
        self.batch_measurement_calls += 1
        self._pause()
        return {key: self._measurements[key] for key in station_ids if key in self._measurements}
