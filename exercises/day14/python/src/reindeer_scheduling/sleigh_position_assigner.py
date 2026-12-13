from __future__ import annotations

from abc import ABC, abstractmethod
from collections.abc import Sequence

from reindeer_scheduling.reindeer import Reindeer


class SleighPositionAssigner(ABC):
    """Strategy for assigning reindeer to sleigh positions.

    Encapsulates the logic for determining which reindeer occupies
    which position in the sleigh formation.
    """

    @abstractmethod
    def assign_positions(self, reindeer: Sequence[Reindeer] | None) -> tuple[Reindeer, ...]:
        """Assigns reindeer to sleigh positions.

        Returns:
            an ordered tuple where index corresponds to position (0 = lead).

        Raises:
            SleighCapacityError: if the team size is invalid.
        """
