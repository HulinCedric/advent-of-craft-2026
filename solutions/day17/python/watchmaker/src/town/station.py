from enum import Enum


class Station(Enum):
    PUMPS = "PUMPS"
    MILL = "MILL"
    FOUNDRY = "FOUNDRY"
    SLEIGH = "SLEIGH"
    RESERVOIR = "RESERVOIR"

    @classmethod
    def named(cls, name: str) -> "Station":
        try:
            return cls[name]
        except KeyError:
            raise ValueError(f"No station named {name}") from None
