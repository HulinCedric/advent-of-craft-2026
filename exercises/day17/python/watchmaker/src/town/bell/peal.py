from dataclasses import dataclass


@dataclass(frozen=True)
class Peal:
    tower: str
    pattern: str
    rounds: int

    def score(self) -> str:
        return " ".join([self.pattern] * self.rounds)
