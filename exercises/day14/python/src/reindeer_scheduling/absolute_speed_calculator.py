from __future__ import annotations

from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.speed_calculator import SpeedCalculator


class AbsoluteSpeedCalculator(SpeedCalculator):
    """Default speed calculator that uses the reindeer's base speed rating."""

    _instance: AbsoluteSpeedCalculator | None = None

    @classmethod
    def get_instance(cls) -> AbsoluteSpeedCalculator:
        """Returns the singleton instance."""
        if cls._instance is None:
            cls._instance = cls()
        return cls._instance

    def calculate_effective_speed(self, reindeer: Reindeer) -> float:
        return reindeer.speed_rating
