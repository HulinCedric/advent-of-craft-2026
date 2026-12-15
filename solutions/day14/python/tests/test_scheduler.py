import pytest

from reindeer_scheduling.scheduler import STANDARD_TEAM, Reindeer, formation


def fit(name, speed):
    return Reindeer(name, speed, True)


def unfit(name, speed):
    return Reindeer(name, speed, False)


def names(team):
    return [r.name for r in formation(team)]


def test_rudolph_leads_even_when_he_is_not_the_fastest():
    assert names([fit("Comet", 44.1), fit("Rudolph", 30.0)])[0] == "Rudolph"


def test_the_others_fly_fastest_first():
    assert names([fit("Vixen", 39.8), fit("Rudolph", 55.0), fit("Comet", 44.1), fit("Dasher", 42.5)]) == [
        "Rudolph", "Comet", "Dasher", "Vixen"]


def test_unfit_reindeer_stay_in_the_stable():
    assert names([fit("Rudolph", 55.0), unfit("Comet", 44.1), fit("Dasher", 42.5)]) == ["Rudolph", "Dasher"]


def test_a_team_of_one_is_refused():
    with pytest.raises(ValueError, match="^Team size must be 2-9, got: 1$"):
        formation([fit("Rudolph", 55.0)])


def test_a_team_of_ten_is_refused():
    with pytest.raises(ValueError, match="^Team size must be 2-9, got: 10$"):
        formation([*STANDARD_TEAM, fit("Olive", 38.0)])


def test_a_team_needs_two_fit_reindeer():
    with pytest.raises(ValueError, match="^Not enough fit reindeer for duty, got: 1$"):
        formation([fit("Rudolph", 55.0), unfit("Comet", 44.1)])
