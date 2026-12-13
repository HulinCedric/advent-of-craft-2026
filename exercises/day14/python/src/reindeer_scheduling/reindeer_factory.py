from __future__ import annotations

from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.reindeer_builder import ReindeerBuilder


class ReindeerFactory:
    """Factory for creating Reindeer instances.

    Centralizes reindeer creation logic for the Christmas Town domain.
    """

    def __init__(self) -> None:
        raise TypeError("Utility class, prevent instantiation")

    @staticmethod
    def create_standard_team() -> tuple[Reindeer, ...]:
        """Creates the full standard team of nine reindeer, as an immutable tuple."""
        return (
            ReindeerFactory._create("Rudolph", 55.0, True),
            ReindeerFactory._create("Dasher", 42.5, False),
            ReindeerFactory._create("Dancer", 41.0, False),
            ReindeerFactory._create("Prancer", 43.2, False),
            ReindeerFactory._create("Vixen", 39.8, False),
            ReindeerFactory._create("Comet", 44.1, False),
            ReindeerFactory._create("Cupid", 40.5, False),
            ReindeerFactory._create("Donner", 42.0, False),
            ReindeerFactory._create("Blitzen", 41.7, False),
        )

    @staticmethod
    def _create(name: str, speed: float, is_lead: bool) -> Reindeer:
        builder = (ReindeerBuilder.a_reindeer()
                   .with_identifier(f"R-{name}")
                   .with_name(name)
                   .with_speed_rating(speed))
        if is_lead:
            builder.as_lead_reindeer()
        return builder.build()
