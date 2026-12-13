import pytest

from reindeer_scheduling.reindeer_impl import ReindeerImpl


def test_should_return_identifier():
    assert ReindeerImpl("R-001", "Dasher", 42.5, False, True).identifier == "R-001"


def test_should_return_name():
    assert ReindeerImpl("R-001", "Dasher", 42.5, False, True).name == "Dasher"


def test_should_return_speed_rating():
    assert ReindeerImpl("R-001", "Dasher", 42.5, False, True).speed_rating == 42.5


def test_should_return_lead_reindeer_flag():
    assert ReindeerImpl("R-001", "Rudolph", 55.0, True, True).is_lead_reindeer


def test_should_reject_blank_name():
    with pytest.raises(ValueError):
        ReindeerImpl("R-001", "  ", 42.5, False, True)


def test_should_reject_zero_speed():
    with pytest.raises(ValueError):
        ReindeerImpl("R-001", "Dasher", 0, False, True)


def test_should_be_equal_when_identifiers_are_equal():
    first = ReindeerImpl("R-001", "Dasher", 42.5, False, True)
    second = ReindeerImpl("R-001", "Dancer", 41.0, False, True)
    assert first == second


def test_should_not_be_equal_when_identifiers_differ():
    first = ReindeerImpl("R-001", "Dasher", 42.5, False, True)
    second = ReindeerImpl("R-002", "Dasher", 42.5, False, True)
    assert first != second


def test_should_format_str():
    reindeer = ReindeerImpl("R-001", "Dasher", 42.5, False, True)
    assert str(reindeer).startswith("Reindeer[id=R-001, name=Dasher")
