from dataclasses import dataclass


@dataclass(frozen=True)
class DistributionRequest:
    available_litres: int
