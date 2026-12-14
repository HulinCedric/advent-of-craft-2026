from stable_time import NOW, hours_ago
from sleigh_team.fitness import ReindeerFitness
from sleigh_team.model import Flight, Reindeer

fitness = ReindeerFitness(lambda: NOW)


def dasher_flying(*flights: Flight) -> Reindeer:
    return Reindeer("Dasher", True, list(flights))


def test_healthy_reindeer_can_fly():
    assert fitness.can_fly(Reindeer("Dasher", True))


def test_sick_reindeer_cannot_fly():
    assert not fitness.can_fly(Reindeer("Comet", False))


def test_a_reindeer_that_flew_exactly_8_hours_can_fly():
    assert fitness.can_fly(dasher_flying(Flight(hours_ago(10), hours_ago(2))))


def test_a_reindeer_that_flew_more_than_8_hours_must_rest():
    assert not fitness.can_fly(dasher_flying(Flight(hours_ago(11), hours_ago(2))))


def test_minutes_add_up_across_flights():
    long_tour = Flight(hours_ago(12), hours_ago(12, 470))
    short_hop = Flight(hours_ago(2), hours_ago(2, 50))

    assert not fitness.can_fly(dasher_flying(long_tour, short_hop))


def test_only_the_part_of_a_flight_inside_the_last_24_hours_counts():
    late_last_night = Flight(hours_ago(26), hours_ago(23))
    this_morning = Flight(hours_ago(10), hours_ago(10, 450))

    assert not fitness.can_fly(dasher_flying(late_last_night, this_morning))


def test_a_flight_that_ended_more_than_24_hours_ago_does_not_count():
    assert fitness.can_fly(dasher_flying(Flight(hours_ago(40), hours_ago(30))))
