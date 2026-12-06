from dataclasses import dataclass


@dataclass(frozen=True)
class Gift:
    name: str
    kg: float
