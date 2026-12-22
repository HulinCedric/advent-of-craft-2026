from collections.abc import Sequence

from town_xmas.water_distribution.domain.distribution_rule import plan
from town_xmas.water_distribution.domain.models import WaterAllocation
from town_xmas.water_distribution.domain.secondary_ports import (
    AllocationRepository,
    DashboardNotifier,
    ValveController,
    ZoneRepository,
)
from town_xmas.water_distribution.application.distribution_request import DistributionRequest


class DistributeWater:
    def execute(self, request: DistributionRequest) -> list[WaterAllocation]:
        raise NotImplementedError


class DistributeWaterService(DistributeWater):
    def __init__(
        self,
        zones: ZoneRepository,
        allocation_repository: AllocationRepository,
        valves: ValveController,
        dashboard: DashboardNotifier,
    ) -> None:
        self._zones = zones
        self._allocation_repository = allocation_repository
        self._valves = valves
        self._dashboard = dashboard

    def execute(self, request: DistributionRequest) -> list[WaterAllocation]:
        allocations = plan(
            self._zones.list_zones(),
            request.available_litres,
        )
        self._allocation_repository.save_allocations(allocations)
        self._valves.apply(allocations)
        self._dashboard.notify(allocations)
        return allocations
