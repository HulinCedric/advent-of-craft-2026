import sys
from collections.abc import Sequence
from typing import TextIO

from town_xmas.dashboard.domain.allocation_notification_policy import (
    AllocationNotificationPolicy,
)
from town_xmas.water_distribution.domain.models import WaterAllocation
from town_xmas.water_distribution.domain.secondary_ports import DashboardNotifier


class ConsoleDashboardNotifier(DashboardNotifier):
    def __init__(self, output: TextIO | None = None) -> None:
        self._output = output or sys.stdout
        self._policy = AllocationNotificationPolicy()

    def notify(self, allocations: Sequence[WaterAllocation]) -> None:
        for notification in self._policy.for_allocations(allocations):
            print(
                f"Tableau de bord : {notification.zone}, "
                f"{notification.litres} L ({notification.priority})",
                file=self._output,
            )
