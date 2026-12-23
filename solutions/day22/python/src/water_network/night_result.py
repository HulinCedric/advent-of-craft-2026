from collections.abc import Mapping
from dataclasses import dataclass
from types import MappingProxyType

from water_network.consumer import Consumer


@dataclass(frozen=True)
class NightResult:
    deliveries: Mapping[Consumer, int]
    remaining_litres: int

    def __post_init__(self) -> None:
        object.__setattr__(self, "deliveries", MappingProxyType(dict(self.deliveries)))

    def delivered(self, consumer: Consumer) -> int:
        return self.deliveries.get(consumer, 0)

    @property
    def total_delivered(self) -> int:
        return sum(self.deliveries.values())
