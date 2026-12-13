import pytest

from reindeer_scheduling.default_sleigh_position_assigner import DefaultSleighPositionAssigner
from reindeer_scheduling.reindeer_impl import ReindeerImpl
from reindeer_scheduling.sleigh_capacity_error import SleighCapacityError
from reindeer_scheduling.speed_calculator import SpeedCalculator

assigner = DefaultSleighPositionAssigner()


def reindeer(name, speed):
    return ReindeerImpl(f"R-{name}", name, speed, False, True)


def rudolph(speed):
    return ReindeerImpl("R-Rudolph", "Rudolph", speed, True, True)


def unfit(name, speed):
    return ReindeerImpl(f"R-{name}", name, speed, False, False)


def names(formation):
    return [r.name for r in formation]


def test_should_assign_rudolph_to_position_zero():
    formation = assigner.assign_positions([reindeer("Comet", 44.1), rudolph(30.0)])
    assert formation[0].name == "Rudolph"


def test_should_assign_fastest_reindeer_first():
    formation = assigner.assign_positions(
        [reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)])
    assert names(formation) == ["Rudolph", "Comet", "Dasher", "Vixen"]


def test_should_filter_out_unfit_reindeer():
    formation = assigner.assign_positions([rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)])
    assert names(formation) == ["Rudolph", "Dasher"]


def test_should_raise_sleigh_capacity_error_for_team_of_one():
    with pytest.raises(SleighCapacityError):
        assigner.assign_positions([rudolph(55.0)])


def test_should_raise_sleigh_capacity_error_for_none():
    with pytest.raises(SleighCapacityError):
        assigner.assign_positions(None)


def test_should_raise_sleigh_capacity_error_when_not_enough_fit_reindeer():
    with pytest.raises(SleighCapacityError):
        assigner.assign_positions([rudolph(55.0), unfit("Comet", 44.1)])


def test_should_return_immutable_formation():
    formation = assigner.assign_positions([rudolph(55.0), reindeer("Comet", 44.1)])
    with pytest.raises(AttributeError):
        formation.append(reindeer("Dasher", 42.5))


def test_should_use_injected_speed_calculator():
    class SlowestFirst(SpeedCalculator):
        def calculate_effective_speed(self, r):
            return -r.speed_rating

    slowest_first = DefaultSleighPositionAssigner(SlowestFirst())
    formation = slowest_first.assign_positions([rudolph(55.0), reindeer("Comet", 44.1), reindeer("Vixen", 39.8)])
    assert names(formation) == ["Rudolph", "Vixen", "Comet"]


def test_should_reject_none_speed_calculator():
    with pytest.raises(ValueError):
        DefaultSleighPositionAssigner(None)
