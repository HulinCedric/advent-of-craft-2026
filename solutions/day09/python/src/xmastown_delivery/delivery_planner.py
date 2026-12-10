from xmastown_delivery import courier
from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift

COURIERS = (
    courier.EMAIL,
    courier.DRONE,
    courier.CLASSIC_SLEIGH,
    courier.MAGIC_SLEIGH_FOR_HEAVY_GIFTS,
    courier.MAGIC_SLEIGH_ACROSS_WATER,
    courier.MAGIC_TRUCK,
)


class DeliveryPlanner:

    def __init__(self, ledger: DeliveryLedger):
        self._ledger = ledger
        self.verbose = False

    def choose_delivery_method(self, gift: Gift | None, destination: Destination | None) -> None:
        if gift is None:
            return
        self._record_couriers(gift, destination)
        self._report_when_skipped(gift, destination)

    def _record_couriers(self, gift: Gift, destination: Destination | None) -> None:
        for carrier in (c for c in COURIERS if c.carries(gift, destination)):
            self._ledger.record(gift, carrier.ledger_code)

    def _report_when_skipped(self, gift: Gift, destination: Destination | None) -> None:
        if self.verbose and not courier.MAGIC_TRUCK.carries(gift, destination):
            print("No destination for " + gift.id + ", skipped")
