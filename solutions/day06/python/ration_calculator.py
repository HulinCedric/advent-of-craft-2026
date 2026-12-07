from decimal import ROUND_DOWN, Decimal

from roster import Elf, Workshop
from tank import Tank

CRAFTSPERSON_BASE = Decimal("3.0")
APPRENTICE_BASE = Decimal("2.0")
NIGHT_SHIFT_FACTOR = Decimal("1.5")
LOW_STOCK_RATIO = Decimal("0.30")
SURVIVAL_FLOOR_LITRES = Decimal("1.5")


def daily_ration_litres(elf: Elf, workshop: Workshop, tank: Tank) -> float:
    ration = base_ration(elf)
    if not is_exempt_from_cuts(workshop):
        ration = reduced_for_low_stock(ration, tank)
    return float(max(SURVIVAL_FLOOR_LITRES, ration).quantize(Decimal("0.1"), rounding=ROUND_DOWN))


def base_ration(elf: Elf) -> Decimal:
    base = APPRENTICE_BASE if elf.role == "APPRENTICE" else CRAFTSPERSON_BASE
    return base * NIGHT_SHIFT_FACTOR if elf.shift == "NIGHT" else base


def is_exempt_from_cuts(workshop: Workshop) -> bool:
    return workshop.kind == "FORGE"


def reduced_for_low_stock(ration: Decimal, tank: Tank) -> Decimal:
    threshold = tank.litres_at(LOW_STOCK_RATIO)
    if tank.stock_litres >= threshold:
        return ration
    return ration * tank.stock_litres / threshold
