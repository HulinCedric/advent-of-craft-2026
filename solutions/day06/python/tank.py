from dataclasses import dataclass
from decimal import Decimal


@dataclass(frozen=True)
class Tank:
    capacity_litres: int
    stock_litres: int

    def __post_init__(self):
        if self.stock_litres < 0:
            raise ValueError(f"stock must not be negative: {self.stock_litres}")

    def litres_at(self, share: Decimal) -> Decimal:
        return share * self.capacity_litres
