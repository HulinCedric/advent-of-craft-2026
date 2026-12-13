from __future__ import annotations

from collections.abc import Sequence

from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError


class SchedulingResult:
    """Immutable result wrapper for scheduling operations.

    Encapsulates the outcome of a scheduling attempt, including
    success/failure status and the resulting formation.
    """

    def __init__(self, success: bool, formation: tuple[Reindeer, ...], error_message: str | None) -> None:
        self._success = success
        self._formation = formation
        self._error_message = error_message

    @classmethod
    def success(cls, formation: Sequence[Reindeer]) -> SchedulingResult:
        """Creates a successful result."""
        return cls(True, tuple(formation), None)

    @classmethod
    def failure(cls, error_message: str) -> SchedulingResult:
        """Creates a failed result."""
        return cls(False, (), error_message)

    @property
    def is_success(self) -> bool:
        """True if scheduling succeeded."""
        return self._success

    @property
    def formation(self) -> tuple[Reindeer, ...]:
        """The sleigh formation (empty on failure)."""
        return self._formation

    @property
    def error_message(self) -> str | None:
        """The error message, or None on success."""
        return self._error_message

    def get_formation_or_raise(self) -> tuple[Reindeer, ...]:
        """Returns the formation or raises if this result represents a failure.

        Raises:
            ReindeerSchedulingError: if this result is a failure.
        """
        if not self._success:
            raise ReindeerSchedulingError(f"Scheduling failed: {self._error_message}")
        return self._formation

    def __str__(self) -> str:
        if self._success:
            return f"SchedulingResult[SUCCESS, formation={len(self._formation)} reindeer]"
        return f"SchedulingResult[FAILED, error={self._error_message}]"
