from collections.abc import Iterable

from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    WaterZone,
)


def plan(zones: Iterable[WaterZone], available_litres: int) -> list[WaterAllocation]:
    remaining_litres = available_litres
    allocations: list[WaterAllocation] = []

    for zone in sorted(zones, key=lambda candidate: candidate.priority, reverse=True):
        if remaining_litres <= 0:
            break

        litres = min(zone.requested_litres, remaining_litres)
        if litres <= 0:
            continue

        allocations.append(
            WaterAllocation(
                zone_id=zone.id,
                zone_name=zone.name,
                litres=litres,
                priority=zone.priority,
            )
        )
        remaining_litres -= litres

    return allocations
