import sys
from collections.abc import Sequence
from typing import TextIO

from town_xmas.dashboard.domain.allocation_notification_policy import (
    AllocationNotificationPolicy,
    ZoneSupply,
)
from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    ZonePriority,
)
from town_xmas.water_distribution.domain.secondary_ports import DashboardNotifier


class ConsoleDashboardNotifier(DashboardNotifier):
    def __init__(self, output: TextIO | None = None) -> None:
        self._output = output or sys.stdout
        self._policy = AllocationNotificationPolicy()

    def notify(self, allocations: Sequence[WaterAllocation]) -> None:
        supplies = [
            ZoneSupply(
                zone=allocation.zone_name,
                litres=allocation.litres,
                priority=(
                    "RepairWorkshop"
                    if allocation.priority == ZonePriority.REPAIR_WORKSHOP
                    else "NonEssential"
                ),
            )
            for allocation in allocations
        ]
        for notification in self._policy.for_allocations(supplies):
            print(
                f"Tableau de bord : {notification.zone}, "
                f"{notification.litres} L ({notification.priority})",
                file=self._output,
            )
