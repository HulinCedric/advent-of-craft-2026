from dataclasses import dataclass


@dataclass(frozen=True)
class Adjustment:
    """A workshop's signed stock adjustment: units produced (> 0) or returned (< 0)."""

    workshop: str
    units: int
