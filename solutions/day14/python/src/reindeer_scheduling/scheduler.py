from dataclasses import dataclass


@dataclass(frozen=True)
class Reindeer:
    name: str
    speed: float
    fit_for_duty: bool


STANDARD_TEAM = (
    Reindeer("Rudolph", 55.0, True),
    Reindeer("Comet", 44.1, True),
    Reindeer("Prancer", 43.2, True),
    Reindeer("Dasher", 42.5, True),
    Reindeer("Donner", 42.0, True),
    Reindeer("Blitzen", 41.7, True),
    Reindeer("Dancer", 41.0, True),
    Reindeer("Cupid", 40.5, True),
    Reindeer("Vixen", 39.8, True),
)


def formation(team):
    if not 2 <= len(team) <= 9:
        raise ValueError(f"Team size must be 2-9, got: {len(team)}")
    fit = sorted((r for r in team if r.fit_for_duty), key=lambda r: (r.name != "Rudolph", -r.speed))
    if len(fit) < 2:
        raise ValueError(f"Not enough fit reindeer for duty, got: {len(fit)}")
    return fit
