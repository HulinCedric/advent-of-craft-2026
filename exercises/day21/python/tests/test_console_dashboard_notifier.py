import io

from town_xmas.dashboard.adapters.console_dashboard_notifier import (
    ConsoleDashboardNotifier,
)
from town_xmas.water_distribution.domain.models import (
    WaterAllocation,
    ZonePriority,
)


def test_writes_one_notification_per_allocation_with_its_priority():
    output = io.StringIO()
    notifier = ConsoleDashboardNotifier(output)

    notifier.notify([
        WaterAllocation("kitchen", "Cuisine", 15, ZonePriority.NON_ESSENTIAL),
        WaterAllocation(
            "network-repair",
            "Réparation",
            5,
            ZonePriority.REPAIR_WORKSHOP,
        ),
    ])

    assert output.getvalue() == (
        "Tableau de bord : Cuisine, 15 L (NonEssential)\n"
        "Tableau de bord : Réparation, 5 L (RepairWorkshop)\n"
    )
