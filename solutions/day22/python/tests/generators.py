"""What Hypothesis can hand to a property: pass these strategies to @given."""

from hypothesis import strategies as st

from water_network.allocation_proposal import AllocationProposal
from water_network.consumer import Consumer
from water_network.priority import Priority
from water_network.water_network import Reading, WaterNetwork

_litres = st.integers(min_value=0, max_value=10_000)

reservoirs = st.integers(min_value=0, max_value=20_000)
"""From 0 to 20,000 litres."""


def _proposal(consumer: Consumer) -> st.SearchStrategy[AllocationProposal]:
    return st.builds(AllocationProposal, st.just(consumer), _litres, st.sampled_from(Priority))


def _reading(consumer: Consumer) -> st.SearchStrategy[Reading]:
    return st.builds(Reading, st.just(consumer), _litres)


proposals = st.tuples(*(_proposal(consumer) for consumer in Consumer)).map(list)
"""One proposal per consumer, any quantity, any priority."""

networks = st.builds(WaterNetwork, reservoirs, st.tuples(*(_reading(consumer) for consumer in Consumer)))
"""A whole night in town: a reservoir and last night's meters."""
