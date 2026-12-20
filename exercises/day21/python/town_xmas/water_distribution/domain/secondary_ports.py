from abc import ABC, abstractmethod
from collections.abc import Sequence

from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    WaterZone,
)


class ZoneRepository(ABC):
    @abstractmethod
    def list_zones(self) -> Sequence[WaterZone]:
        raise NotImplementedError


class AllocationRepository(ABC):
    @abstractmethod
    def save_allocations(self, allocations: Sequence[WaterAllocation]) -> None:
        raise NotImplementedError


class ValveController(ABC):
    @abstractmethod
    def apply(self, allocations: Sequence[WaterAllocation]) -> None:
        raise NotImplementedError


class DashboardNotifier(ABC):
    @abstractmethod
    def notify(self, allocations: Sequence[WaterAllocation]) -> None:
        raise NotImplementedError
