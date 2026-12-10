from collections.abc import Callable
from dataclasses import dataclass

from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift


@dataclass(frozen=True)
class Courier:
    ledger_code: str
    carries: Callable[[Gift, Destination | None], bool]


def _is_near_for_deliveries(destination: Destination | None) -> bool:
    return destination is not None and destination.is_near_for_deliveries


EMAIL = Courier("EML", lambda gift, destination: gift.is_digital)
DRONE = Courier("DRN", lambda gift, destination: _is_near_for_deliveries(destination) and gift.fits_a_drone)
CLASSIC_SLEIGH = Courier(
    "SLG",
    lambda gift, destination: _is_near_for_deliveries(destination)
    and gift.fits_a_classic_sleigh
    and not gift.fits_a_drone,
)
MAGIC_SLEIGH_FOR_HEAVY_GIFTS = Courier(
    "SLG_MAGIC", lambda gift, destination: _is_near_for_deliveries(destination) and not gift.fits_a_classic_sleigh
)
MAGIC_SLEIGH_ACROSS_WATER = Courier(
    "SLG_MAGIC", lambda gift, destination: destination is not None and destination.crosses_water
)
MAGIC_TRUCK = Courier("TRK_MAGIC", lambda gift, destination: gift.is_digital or destination is not None)
