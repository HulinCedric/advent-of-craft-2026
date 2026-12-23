"""Properties hold for every input Hypothesis generates (1,000 tries here), not just for a few examples.

When one fails, Hypothesis shrinks the input to the smallest counterexample it can find and prints it.
"""

from dataclasses import replace

from hypothesis import given, settings
from hypothesis import strategies as st

from generators import networks, proposals, reservoirs
from water_network.christmas_town import ChristmasTown
from water_network.consumer import Consumer, Need
from water_network.distribution import distribute
from water_network.forecast_optimizer import ForecastOptimizer
from water_network.priority import Priority

TRIES = settings(max_examples=1_000)


@TRIES
@given(reservoirs, proposals)
def test_nobody_receives_more_than_they_asked_for(reservoir_litres, proposals):
    night = distribute(reservoir_litres, proposals)

    for proposal in proposals:
        assert night.delivered(proposal.consumer) <= proposal.requested_litres


@TRIES
@given(reservoirs, proposals)
def test_article_i_every_litre_is_accounted_for(reservoir_litres, proposals):
    night = distribute(reservoir_litres, proposals)

    assert night.remaining_litres >= 0
    assert night.total_delivered + night.remaining_litres == reservoir_litres


@TRIES
@given(reservoirs, proposals)
def test_article_ii_essential_needs_come_first(reservoir_litres, proposals):
    night = distribute(reservoir_litres, proposals)

    essentials_short = any(
        night.delivered(proposal.consumer) < proposal.requested_litres
        for proposal in proposals
        if proposal.consumer.need is Need.ESSENTIAL
    )
    if essentials_short:
        for proposal in proposals:
            if proposal.consumer.need is Need.DISCRETIONARY:
                assert night.delivered(proposal.consumer) == 0


@TRIES
@given(reservoirs, proposals, st.sampled_from(Priority))
def test_article_iii_the_ai_cannot_decide_for_the_town(reservoir_litres, proposals, self_assigned):
    asked_differently = [
        replace(proposal, priority=self_assigned) if proposal.consumer is Consumer.AI_COOLING else proposal
        for proposal in proposals
    ]

    night = distribute(reservoir_litres, proposals)
    other_night = distribute(reservoir_litres, asked_differently)

    for consumer in Consumer:
        assert other_night.delivered(consumer) == night.delivered(consumer)


@TRIES
@given(networks)
def test_the_town_keeps_its_promises_every_night(network):
    night = ChristmasTown(ForecastOptimizer()).night(network)

    assert night.total_delivered + night.remaining_litres == network.reservoir_litres
