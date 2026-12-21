from dataclasses import dataclass

from water_network.consumer import Consumer
from water_network.priority import Priority


@dataclass(frozen=True)
class AllocationProposal:
    consumer: Consumer
    requested_litres: int
    priority: Priority
