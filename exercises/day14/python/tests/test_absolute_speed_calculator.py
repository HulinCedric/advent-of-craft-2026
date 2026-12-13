from reindeer_scheduling.absolute_speed_calculator import AbsoluteSpeedCalculator
from reindeer_scheduling.reindeer_impl import ReindeerImpl


def test_should_return_same_instance_every_time():
    assert AbsoluteSpeedCalculator.get_instance() is AbsoluteSpeedCalculator.get_instance()


def test_should_return_speed_rating_as_effective_speed():
    dasher = ReindeerImpl("R-001", "Dasher", 42.5, False, True)
    assert AbsoluteSpeedCalculator.get_instance().calculate_effective_speed(dasher) == 42.5


def test_should_sort_fastest_first_with_sort_key():
    vixen = ReindeerImpl("R-001", "Vixen", 39.8, False, True)
    comet = ReindeerImpl("R-002", "Comet", 44.1, False, True)
    reindeer = [vixen, comet]
    reindeer.sort(key=AbsoluteSpeedCalculator.get_instance().to_sort_key())
    assert reindeer == [comet, vixen]
