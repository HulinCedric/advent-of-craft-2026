from collections.abc import Sequence

from town_xmas.application.ports import DashboardNotifier
from town_xmas.domain.models import WaterAllocation


class ConsoleDashboardNotifier(DashboardNotifier):
    def notify_dashboard(self, allocations: Sequence[WaterAllocation]) -> None:
        print(
            "Tableau de bord mis à jour : "
            f"{len(allocations)} zones alimentées."
        )
