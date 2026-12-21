"""Winter nights in Christmas Town, the same ones every run and in every language of this exercise."""

from water_network.consumer import Consumer
from water_network.water_network import Reading, WaterNetwork

WINTER_SEED = 2212

_MULTIPLIER = 0x5DEECE66D
_MASK = (1 << 48) - 1
_INT_MAX = 0x7FFFFFFF


def tonight() -> WaterNetwork:
    return WaterNetwork(
        10_000,
        (
            Reading(Consumer.HOMES, 1_500),
            Reading(Consumer.REPAIRS, 900),
            Reading(Consumer.FACTORY, 1_300),
            Reading(Consumer.AI_COOLING, 2_500),
        ),
    )


class Nights:
    def __init__(self, seed: int) -> None:
        self._random = _JavaRandom(seed)

    def next(self) -> WaterNetwork:
        return WaterNetwork(
            self._between(500, 14_000),
            (
                Reading(Consumer.HOMES, self._between(400, 2_200)),
                Reading(Consumer.REPAIRS, self._between(100, 1_200)),
                Reading(Consumer.FACTORY, self._between(300, 2_500)),
                Reading(Consumer.AI_COOLING, self._between(500, 3_000)),
            ),
        )

    def _between(self, low: int, high: int) -> int:
        return low + self._random.next_int(high - low + 1)


class _JavaRandom:
    """Same sequence as java.util.Random, so that every stack simulates the same winter."""

    def __init__(self, seed: int) -> None:
        self._state = (seed ^ _MULTIPLIER) & _MASK

    def next_int(self, bound: int) -> int:
        if bound & (bound - 1) == 0:
            return (bound * self._next_bits()) >> 31
        while True:
            bits = self._next_bits()
            value = bits % bound
            if bits - value + (bound - 1) <= _INT_MAX:
                return value

    def _next_bits(self) -> int:
        self._state = (self._state * _MULTIPLIER + 0xB) & _MASK
        return self._state >> 17
