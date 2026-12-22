from dataclasses import dataclass
from enum import IntEnum


class ZonePriority(IntEnum):
    NON_ESSENTIAL = 0
    REPAIR_WORKSHOP = 1


@dataclass(frozen=True)
class WaterZone:
    id: str
    name: str
    requested_litres: int
    priority: ZonePriority


@dataclass(frozen=True)
class WaterAllocation:
    zone_id: str
    zone_name: str
    litres: int
    priority: ZonePriority
