from __future__ import annotations

from abc import ABC, abstractmethod
from functools import cmp_to_key
from typing import Any, Callable

from reindeer_scheduling.reindeer import Reindeer


class SpeedCalculator(ABC):
    """Strategy for calculating the effective speed of a reindeer.

    Different scheduling scenarios may require different speed calculation
    approaches (e.g., accounting for wind, altitude, or gift load).
    """

    @abstractmethod
    def calculate_effective_speed(self, reindeer: Reindeer) -> float:
        """Calculates the effective speed for the given reindeer."""

    def to_sort_key(self) -> Callable[[Reindeer], Any]:
        """Creates a sort key that orders reindeer by effective speed, fastest first."""

        def compare(a: Reindeer, b: Reindeer) -> int:
            first, second = self.calculate_effective_speed(b), self.calculate_effective_speed(a)
            return (first > second) - (first < second)

        return cmp_to_key(compare)
