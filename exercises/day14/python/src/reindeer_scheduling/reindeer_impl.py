from __future__ import annotations

from reindeer_scheduling.reindeer import Reindeer


class ReindeerImpl(Reindeer):
    """Default implementation of the Reindeer abstract base class.

    Encapsulates the state of a single reindeer entity within the
    Christmas Town scheduling domain.

    Raises:
        ValueError: if any parameter is invalid.
    """

    def __init__(self, identifier: str | None, name: str | None, speed_rating: float,
                 lead_reindeer: bool, fit_for_duty: bool) -> None:
        if identifier is None or not identifier.strip():
            raise ValueError("Reindeer identifier must not be null or blank")
        if name is None or not name.strip():
            raise ValueError("Reindeer name must not be null or blank")
        if speed_rating <= 0:
            raise ValueError(f"Speed rating must be positive, got: {speed_rating}")
        self._identifier = identifier
        self._name = name
        self._speed_rating = speed_rating
        self._lead_reindeer = lead_reindeer
        self._fit_for_duty = fit_for_duty

    @property
    def identifier(self) -> str:
        return self._identifier

    @property
    def name(self) -> str:
        return self._name

    @property
    def speed_rating(self) -> float:
        return self._speed_rating

    @property
    def is_lead_reindeer(self) -> bool:
        return self._lead_reindeer

    @property
    def is_fit_for_duty(self) -> bool:
        return self._fit_for_duty

    def __str__(self) -> str:
        return (f"Reindeer[id={self._identifier}, name={self._name}, speed={self._speed_rating:.1f}, "
                f"lead={str(self._lead_reindeer).lower()}, fit={str(self._fit_for_duty).lower()}]")

    def __eq__(self, other: object) -> bool:
        if self is other:
            return True
        if not isinstance(other, ReindeerImpl):
            return NotImplemented
        return self._identifier == other._identifier

    def __hash__(self) -> int:
        return hash(self._identifier)
