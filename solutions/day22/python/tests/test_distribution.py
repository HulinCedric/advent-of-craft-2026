from water_network.allocation_proposal import AllocationProposal
from water_network.christmas_town import ChristmasTown
from water_network.consumer import Consumer
from water_network.distribution import distribute
from water_network.forecast_optimizer import ForecastOptimizer
from water_network.priority import Priority
from water_network.water_network import Reading, WaterNetwork


def test_everyone_is_served_when_the_reservoir_is_full():
    night = distribute(
        10_000,
        [
            AllocationProposal(Consumer.HOMES, 1_200, Priority.HIGH),
            AllocationProposal(Consumer.REPAIRS, 500, Priority.NORMAL),
            AllocationProposal(Consumer.FACTORY, 1_300, Priority.NORMAL),
        ],
    )

    assert night.delivered(Consumer.HOMES) == 1_200
    assert night.delivered(Consumer.REPAIRS) == 500
    assert night.delivered(Consumer.FACTORY) == 1_300
    assert night.remaining_litres == 7_000


def test_higher_priority_is_served_first():
    night = distribute(
        4_000,
        [
            AllocationProposal(Consumer.FACTORY, 3_000, Priority.LOW),
            AllocationProposal(Consumer.HOMES, 3_000, Priority.CRITICAL),
        ],
    )

    assert night.delivered(Consumer.HOMES) == 3_000
    assert night.delivered(Consumer.FACTORY) == 1_000


def test_a_shortage_is_shared_in_proportion_to_the_requests():
    night = distribute(
        3_000,
        [
            AllocationProposal(Consumer.HOMES, 2_000, Priority.NORMAL),
            AllocationProposal(Consumer.REPAIRS, 4_000, Priority.NORMAL),
        ],
    )

    assert night.delivered(Consumer.HOMES) == 1_000
    assert night.delivered(Consumer.REPAIRS) == 2_000
    assert night.remaining_litres == 0


def test_a_litre_that_cannot_be_split_stays_in_the_reservoir():
    night = distribute(
        1,
        [
            AllocationProposal(Consumer.HOMES, 2, Priority.CRITICAL),
            AllocationProposal(Consumer.REPAIRS, 2, Priority.CRITICAL),
        ],
    )

    assert night.total_delivered + night.remaining_litres == 1


def test_homes_get_a_margin_on_cold_nights():
    town = ChristmasTown(ForecastOptimizer())

    night = town.night(WaterNetwork(20_000, (Reading(Consumer.HOMES, 1_000), Reading(Consumer.REPAIRS, 400))))

    assert night.delivered(Consumer.HOMES) == 1_100
    assert night.delivered(Consumer.REPAIRS) == 400
