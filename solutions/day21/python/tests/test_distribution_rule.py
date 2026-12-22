from town_xmas.water_distribution.domain.distribution_rule import plan
from town_xmas.water_distribution.domain.models import (
    WaterZone,
    ZonePriority,
)


def test_serves_the_repair_workshop_first_whatever_the_order_of_the_zones():
    zones = [
        WaterZone("decorations", "Décorations", 40, ZonePriority.NON_ESSENTIAL),
        WaterZone("network-repair", "Réparation", 20, ZonePriority.REPAIR_WORKSHOP),
    ]

    allocations = plan(zones, 25)

    assert [
        (allocation.zone_id, allocation.litres)
        for allocation in allocations
    ] == [
        ("network-repair", 20),
        ("decorations", 5),
    ]


def test_stops_allocating_when_the_water_runs_out():
    zones = [
        WaterZone("network-repair", "Réparation", 20, ZonePriority.REPAIR_WORKSHOP),
        WaterZone("decorations", "Décorations", 40, ZonePriority.NON_ESSENTIAL),
    ]

    allocations = plan(zones, 20)

    assert [
        (allocation.zone_id, allocation.litres)
        for allocation in allocations
    ] == [("network-repair", 20)]
