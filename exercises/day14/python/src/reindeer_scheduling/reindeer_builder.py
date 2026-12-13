from __future__ import annotations

from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.reindeer_impl import ReindeerImpl
from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError


class ReindeerBuilder:
    """Fluent builder for constructing Reindeer instances.

    Provides a type-safe, immutable construction path for reindeer
    entities with sensible defaults and validation.

        dasher = (ReindeerBuilder.a_reindeer()
                  .with_identifier("R-001")
                  .with_name("Dasher")
                  .with_speed_rating(42.5)
                  .build())
    """

    def __init__(self) -> None:
        self._identifier: str | None = None
        self._name: str | None = None
        self._speed_rating = 0.0
        self._lead_reindeer = False
        self._fit_for_duty = True

    @staticmethod
    def a_reindeer() -> ReindeerBuilder:
        """Creates a new builder instance."""
        return ReindeerBuilder()

    def with_identifier(self, identifier: str) -> ReindeerBuilder:
        """Sets the unique identifier."""
        self._identifier = identifier
        return self

    def with_name(self, name: str) -> ReindeerBuilder:
        """Sets the reindeer name."""
        self._name = name
        return self

    def with_speed_rating(self, speed_rating: float) -> ReindeerBuilder:
        """Sets the speed rating in miles per hour."""
        self._speed_rating = speed_rating
        return self

    def as_lead_reindeer(self) -> ReindeerBuilder:
        """Marks this reindeer as the lead reindeer."""
        self._lead_reindeer = True
        return self

    def unfit_for_duty(self) -> ReindeerBuilder:
        """Marks this reindeer as not fit for duty."""
        self._fit_for_duty = False
        return self

    def build(self) -> Reindeer:
        """Builds and returns the Reindeer instance.

        Raises:
            ReindeerSchedulingError: if validation fails.
        """
        try:
            return ReindeerImpl(self._identifier, self._name, self._speed_rating,
                                self._lead_reindeer, self._fit_for_duty)
        except ValueError as e:
            raise ReindeerSchedulingError(f"Failed to build reindeer: {e}") from e
