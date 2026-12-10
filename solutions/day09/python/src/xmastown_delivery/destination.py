from dataclasses import dataclass
from typing import ClassVar


@dataclass(frozen=True)
class Destination:
    NEAR_FOR_DELIVERIES_LIMIT_KM: ClassVar[int] = 500

    city: str
    distance_km: int
    crosses_sea: bool
    crosses_ocean: bool

    @property
    def is_near_for_deliveries(self) -> bool:
        return self.distance_km <= Destination.NEAR_FOR_DELIVERIES_LIMIT_KM

    @property
    def crosses_water(self) -> bool:
        return self.crosses_sea or self.crosses_ocean

    def is_near(self) -> bool:
        return self.distance_km < 500
