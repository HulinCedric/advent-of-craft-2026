from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift


class GiftBuilder:

    def __init__(self, is_digital: bool):
        self._is_digital = is_digital
        self._weight_in_grams = 1200

    def weighing(self, grams: int) -> "GiftBuilder":
        self._weight_in_grams = grams
        return self

    def build(self) -> Gift:
        return Gift("G001", "Gift", self._weight_in_grams, self._is_digital)


class DestinationBuilder:

    def __init__(self):
        self._distance_km = 120
        self._crosses_sea = False
        self._crosses_ocean = False

    def at(self, distance_km: int) -> "DestinationBuilder":
        self._distance_km = distance_km
        return self

    def across_the_sea(self) -> "DestinationBuilder":
        self._crosses_sea = True
        return self

    def across_the_ocean(self) -> "DestinationBuilder":
        self._crosses_ocean = True
        return self

    def build(self) -> Destination:
        return Destination("City", self._distance_km, self._crosses_sea, self._crosses_ocean)


def a_parcel() -> GiftBuilder:
    return GiftBuilder(is_digital=False)


def a_digital_gift() -> GiftBuilder:
    return GiftBuilder(is_digital=True)


def a_destination() -> DestinationBuilder:
    return DestinationBuilder()
