import pytest

from reindeer_scheduling.reindeer_factory import ReindeerFactory


def test_should_create_standard_team_of_nine():
    assert len(ReindeerFactory.create_standard_team()) == 9


def test_should_create_standard_team_with_rudolph():
    team = ReindeerFactory.create_standard_team()
    assert any(r.name == "Rudolph" for r in team)


def test_should_create_immutable_standard_team():
    team = ReindeerFactory.create_standard_team()
    with pytest.raises(AttributeError):
        team.append(team[0])
