from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift


class DeliveryManagerHelper:

    EMAIL = "EMAIL"
    CLASSIC_SLEIGH = "CLASSIC_SLEIGH"
    MAGIC_SLEIGH = "MAGIC_SLEIGH"
    MAGIC_TRUCK = "MAGIC_TRUCK"

    NEAR_LIMIT_KM = 500
    MAX_CLASSIC_SLEIGH_WEIGHT = 30000

    # Converts a delivery mode into its short code
    @staticmethod
    def code_for(mode):
        if mode is None:
            return None
        if mode == DeliveryManagerHelper.EMAIL:
            return "EML"
        elif mode == DeliveryManagerHelper.CLASSIC_SLEIGH:
            return "SLG"
        elif mode == DeliveryManagerHelper.MAGIC_SLEIGH:
            return "SLG_MAGIC"
        elif mode == DeliveryManagerHelper.MAGIC_TRUCK:
            return "TRK_MAGIC"
        else:
            return None

    @staticmethod
    def is_heavy(gift: Gift) -> bool:
        return gift.get_weight_in_grams() > DeliveryManagerHelper.MAX_CLASSIC_SLEIGH_WEIGHT

    @staticmethod
    def is_water(destination: Destination) -> bool:
        return destination.is_crosses_sea() or destination.is_crosses_ocean()
