from collections.abc import Sequence
from typing import Protocol

from town_xmas.application.distribution_request import DistributionRequest
from town_xmas.domain.models import WaterAllocation, WaterZone


class DistributeWater(Protocol):
    def execute(self, request: DistributionRequest) -> list[WaterAllocation]: ...


class ZoneRepository(Protocol):
    def list_demanding_zones(self) -> list[WaterZone]: ...

    def save_allocations(self, allocations: Sequence[WaterAllocation]) -> None: ...


class ValveController(Protocol):
    def apply(self, allocations: Sequence[WaterAllocation]) -> None: ...


class DashboardNotifier(Protocol):
    def notify_dashboard(self, allocations: Sequence[WaterAllocation]) -> None: ...
