import math
from dataclasses import dataclass

from elf_payroll.week import Week


@dataclass(frozen=True)
class Pay:
    elf_id: str
    week: Week
    amount: float
    kind: str

    def __post_init__(self) -> None:
        object.__setattr__(self, "amount", math.floor(self.amount * 100.0 + 0.5) / 100.0)
