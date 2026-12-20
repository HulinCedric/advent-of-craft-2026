from collections.abc import Sequence

from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    WaterZone,
)
from town_xmas.water_distribution.domain.secondary_ports import (
    AllocationRepository,
    ValveController,
    ZoneRepository,
)


class InMemoryZoneRepository(ZoneRepository):
    def __init__(self, zones: Sequence[WaterZone]) -> None:
        self._zones = list(zones)

    def list_zones(self) -> Sequence[WaterZone]:
        return list(self._zones)


class InMemoryAllocationRepository(AllocationRepository):
    def __init__(self) -> None:
        self.allocations: list[WaterAllocation] = []

    def save_allocations(self, allocations: Sequence[WaterAllocation]) -> None:
        self.allocations.extend(allocations)


class RecordingValveController(ValveController):
    def __init__(self) -> None:
        self.allocations: list[WaterAllocation] = []

    def apply(self, allocations: Sequence[WaterAllocation]) -> None:
        self.allocations.extend(allocations)
