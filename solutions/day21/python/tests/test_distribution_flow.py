import io

from town_xmas.dashboard.adapters.console_dashboard_notifier import (
    ConsoleDashboardNotifier,
)
from town_xmas.infrastructure.in_memory_adapters import (
    InMemoryAllocationRepository,
    InMemoryZoneRepository,
    RecordingValveController,
)
from town_xmas.water_distribution.application.distribution_request import DistributionRequest
from town_xmas.water_distribution.application.distribute_water_service import (
    DistributeWaterService,
)
from town_xmas.water_distribution.domain.models import (
    WaterZone,
    ZonePriority,
)


def test_allocates_water_and_notifies_the_dashboard():
    zones = InMemoryZoneRepository([
        WaterZone(
            "decorations",
            "Atelier de décorations",
            40,
            ZonePriority.NON_ESSENTIAL,
        ),
        WaterZone(
            "network-repair",
            "Atelier de réparation du réseau",
            20,
            ZonePriority.REPAIR_WORKSHOP,
        ),
    ])
    allocations = InMemoryAllocationRepository()
    valves = RecordingValveController()
    dashboard_output = io.StringIO()
    use_case = DistributeWaterService(
        zones,
        allocations,
        valves,
        ConsoleDashboardNotifier(dashboard_output),
    )

    result = use_case.execute(DistributionRequest(available_litres=30))

    assert [
        (allocation.zone_id, allocation.litres)
        for allocation in result
    ] == [
        ("network-repair", 20),
        ("decorations", 10),
    ]
    assert allocations.allocations == result
    assert valves.allocations == result
    assert dashboard_output.getvalue() == (
        "Tableau de bord : Atelier de réparation du réseau, 20 L (RepairWorkshop)\n"
        "Tableau de bord : Atelier de décorations, 10 L (NonEssential)\n"
    )
