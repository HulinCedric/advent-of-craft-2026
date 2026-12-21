"""Properties hold for every input Hypothesis generates (1,000 tries here), not just for a few examples.

When one fails, Hypothesis shrinks the input to the smallest counterexample it can find and prints it.
"""

from hypothesis import given, settings

from generators import proposals, reservoirs
from water_network.distribution import distribute

TRIES = settings(max_examples=1_000)


@TRIES
@given(reservoirs, proposals)
def test_nobody_receives_more_than_they_asked_for(reservoir_litres, proposals):
    night = distribute(reservoir_litres, proposals)

    for proposal in proposals:
        assert night.delivered(proposal.consumer) <= proposal.requested_litres
