from dataclasses import dataclass
from typing import ClassVar


@dataclass(frozen=True)
class Gift:
    CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS: ClassVar[int] = 30_000
    DRONE_WEIGHT_LIMIT_IN_GRAMS: ClassVar[int] = 1_000

    id: str
    name: str
    weight_in_grams: int
    is_digital: bool

    @property
    def fits_a_classic_sleigh(self) -> bool:
        return self.weight_in_grams <= Gift.CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS

    @property
    def fits_a_drone(self) -> bool:
        return not self.is_digital and self.weight_in_grams < Gift.DRONE_WEIGHT_LIMIT_IN_GRAMS
