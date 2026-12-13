from __future__ import annotations

from collections.abc import Sequence

from reindeer_scheduling.absolute_speed_calculator import AbsoluteSpeedCalculator
from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.sleigh_capacity_error import SleighCapacityError
from reindeer_scheduling.sleigh_position_assigner import SleighPositionAssigner
from reindeer_scheduling.speed_calculator import SpeedCalculator

_DEFAULT = object()


class DefaultSleighPositionAssigner(SleighPositionAssigner):
    """Default implementation of SleighPositionAssigner.

    Assigns positions based on speed rating (fastest first), with the
    lead reindeer (Rudolph) always in position 0.
    """

    MIN_TEAM_SIZE = 2
    MAX_TEAM_SIZE = 9

    def __init__(self, speed_calculator: SpeedCalculator | None | object = _DEFAULT) -> None:
        if speed_calculator is _DEFAULT:
            speed_calculator = AbsoluteSpeedCalculator.get_instance()
        if speed_calculator is None:
            raise ValueError("SpeedCalculator must not be null")
        self._speed_calculator: SpeedCalculator = speed_calculator  # type: ignore[assignment]

    def assign_positions(self, reindeer: Sequence[Reindeer] | None) -> tuple[Reindeer, ...]:
        if reindeer is None:
            raise SleighCapacityError("Reindeer list must not be null")
        if len(reindeer) < self.MIN_TEAM_SIZE or len(reindeer) > self.MAX_TEAM_SIZE:
            raise SleighCapacityError(
                f"Team size must be between {self.MIN_TEAM_SIZE} and {self.MAX_TEAM_SIZE}, got: {len(reindeer)}")

        fit_reindeer = [r for r in reindeer if r.is_fit_for_duty]

        if len(fit_reindeer) < self.MIN_TEAM_SIZE:
            raise SleighCapacityError(f"Not enough fit reindeer for duty, got: {len(fit_reindeer)}")

        sorted_reindeer = sorted(fit_reindeer, key=self._speed_calculator.to_sort_key())

        result: list[Reindeer] = []
        lead = next((r for r in sorted_reindeer if r.is_lead_reindeer), sorted_reindeer[0])

        result.append(lead)
        for r in sorted_reindeer:
            if r != lead and len(result) < self.MAX_TEAM_SIZE:
                result.append(r)

        return tuple(result)
