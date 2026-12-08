from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.delivery_manager_helper import DeliveryManagerHelper


class DeliveryPlanner:

    def __init__(self, ledger: DeliveryLedger):
        self._ledger = ledger
        self.verbose = False

    def choose_delivery_method(self, gift, destination):
        if gift is not None:
            if gift.is_digital():
                code = DeliveryManagerHelper.code_for(DeliveryManagerHelper.EMAIL)
                if code is not None:
                    self._ledger.record(gift, code)
            if destination is not None:
                if destination.get_distance_km() <= DeliveryManagerHelper.NEAR_LIMIT_KM:
                    if DeliveryManagerHelper.is_heavy(gift):
                        self._ledger.record(gift, DeliveryManagerHelper.code_for(DeliveryManagerHelper.MAGIC_SLEIGH))
                    else:
                        self._ledger.record(gift, DeliveryManagerHelper.code_for(DeliveryManagerHelper.CLASSIC_SLEIGH))
                if DeliveryManagerHelper.is_water(destination):
                    self._ledger.record(gift, DeliveryManagerHelper.code_for(DeliveryManagerHelper.MAGIC_SLEIGH))
            else:
                if not gift.is_digital():
                    if self.verbose:
                        print("No destination for " + gift.get_id() + ", skipped")
                    return
            self._ledger.record(gift, DeliveryManagerHelper.code_for(DeliveryManagerHelper.MAGIC_TRUCK))
