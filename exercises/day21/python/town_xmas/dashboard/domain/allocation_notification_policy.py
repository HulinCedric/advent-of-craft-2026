from dataclasses import dataclass
from collections.abc import Sequence

from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    ZonePriority,
)


@dataclass(frozen=True)
class Notification:
    zone: str
    litres: int
    priority: str


class AllocationNotificationPolicy:
    def for_allocations(
        self,
        allocations: Sequence[WaterAllocation],
    ) -> list[Notification]:
        return [
            Notification(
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
