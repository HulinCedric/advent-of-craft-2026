import math
from collections.abc import Sequence

from water_network.allocation_proposal import AllocationProposal
from water_network.consumer import Consumer
from water_network.night_result import NightResult
from water_network.priority import Priority


def distribute(reservoir_litres: int, proposals: Sequence[AllocationProposal]) -> NightResult:
    tiers: dict[Priority, list[AllocationProposal]] = {}
    for proposal in sorted(proposals, key=lambda proposal: proposal.priority.value):
        tiers.setdefault(proposal.priority, []).append(proposal)

    deliveries: dict[Consumer, int] = {}
    remaining = reservoir_litres

    for tier in tiers.values():
        tier_demand = sum(proposal.requested_litres for proposal in tier)
        if tier_demand <= remaining:
            for proposal in tier:
                deliveries[proposal.consumer] = proposal.requested_litres
            remaining -= tier_demand
        else:
            # Not enough for this tier: share what is left fairly, in proportion to each request.
            for proposal in tier:
                share = math.floor(remaining * proposal.requested_litres / tier_demand + 0.5)
                deliveries[proposal.consumer] = share
            remaining = 0

    return NightResult(deliveries, remaining)
