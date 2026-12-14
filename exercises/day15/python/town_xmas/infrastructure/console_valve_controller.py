from collections.abc import Sequence

from town_xmas.application.ports import ValveController
from town_xmas.domain.models import WaterAllocation


class ConsoleValveController(ValveController):
    def apply(self, allocations: Sequence[WaterAllocation]) -> None:
        for allocation in allocations:
            print(
                f"Vanne ouverte pour {allocation.zone_name} : "
                f"{allocation.litres} L"
            )
