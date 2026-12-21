from dataclasses import dataclass

from water_network.consumer import Consumer


@dataclass(frozen=True)
class Reading:
    """What a consumer's meter recorded last night, in litres."""

    consumer: Consumer
    litres: int


@dataclass(frozen=True)
class WaterNetwork:
    reservoir_litres: int
    readings: tuple[Reading, ...]

    def last_night(self, consumer: Consumer) -> int:
        return sum(reading.litres for reading in self.readings if reading.consumer is consumer)
