from typing import Protocol

from water_network.allocation_proposal import AllocationProposal
from water_network.water_network import WaterNetwork


class Optimizer(Protocol):
    def recommend(self, network: WaterNetwork) -> list[AllocationProposal]: ...
