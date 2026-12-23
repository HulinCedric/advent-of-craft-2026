from enum import Enum


class Need(Enum):
    ESSENTIAL = "essential"
    DISCRETIONARY = "discretionary"


class Consumer(Enum):
    HOMES = ("Homes", Need.ESSENTIAL)
    REPAIRS = ("Repair workshop", Need.ESSENTIAL)
    FACTORY = ("Toy factory", Need.DISCRETIONARY)
    AI_COOLING = ("AI cooling", Need.DISCRETIONARY)

    def __init__(self, label: str, need: Need) -> None:
        self.label = label
        self.need = need

    def __repr__(self) -> str:
        return f"Consumer.{self.name}"
