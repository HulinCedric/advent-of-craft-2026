from town_xmas.application.distribution_request import DistributionRequest
from town_xmas.application.ports import (
    DashboardNotifier,
    DistributeWater,
    ValveController,
    ZoneRepository,
)
from town_xmas.domain.distribution_rule import plan
from town_xmas.domain.models import WaterAllocation


class DistributeWaterService(DistributeWater):
    def __init__(
        self,
        zones: ZoneRepository,
        valves: ValveController,
        dashboard: DashboardNotifier,
    ) -> None:
        self._zones = zones
        self._valves = valves
        self._dashboard = dashboard

    def execute(self, request: DistributionRequest) -> list[WaterAllocation]:
        candidates = self._zones.list_demanding_zones()
        allocations = plan(candidates, request.available_litres)

        self._zones.save_allocations(allocations)
        self._valves.apply(allocations)
        self._dashboard.notify_dashboard(allocations)
        return allocations
