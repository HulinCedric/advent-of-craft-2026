from dataclasses import dataclass
from collections.abc import Sequence

@dataclass(frozen=True)
class ZoneSupply:
    zone: str
    litres: int
    priority: str


@dataclass(frozen=True)
class Notification:
    zone: str
    litres: int
    priority: str


class AllocationNotificationPolicy:
    def for_allocations(
        self,
        supplies: Sequence[ZoneSupply],
    ) -> list[Notification]:
        return [
            Notification(
                zone=supply.zone,
                litres=supply.litres,
                priority=supply.priority,
            )
            for supply in supplies
        ]
