from collections.abc import Sequence

from water_network.allocation_proposal import AllocationProposal
from water_network.consumer import Consumer, Need
from water_network.night_result import NightResult

SERVING_ORDER = (Need.ESSENTIAL, Need.DISCRETIONARY)


def distribute(reservoir_litres: int, proposals: Sequence[AllocationProposal]) -> NightResult:
    deliveries: dict[Consumer, int] = {}
    remaining = reservoir_litres

    for need in SERVING_ORDER:
        tier = _tier_of(need, proposals)
        short_tier = _demand_of(tier) > remaining
        served = _serve(tier, remaining)
        deliveries.update(served)
        remaining -= sum(served.values())
        if short_tier:
            break

    return NightResult(deliveries, remaining)


def _tier_of(need: Need, proposals: Sequence[AllocationProposal]) -> list[AllocationProposal]:
    return [proposal for proposal in proposals if proposal.consumer.need is need]


def _demand_of(tier: Sequence[AllocationProposal]) -> int:
    return sum(proposal.requested_litres for proposal in tier)


def _serve(tier: Sequence[AllocationProposal], available: int) -> dict[Consumer, int]:
    demand = _demand_of(tier)
    return {
        proposal.consumer: (
            proposal.requested_litres
            if demand <= available
            else _share_rounded_down(available, proposal.requested_litres, demand)
        )
        for proposal in tier
    }


def _share_rounded_down(available: int, requested: int, demand: int) -> int:
    return available * requested // demand
