import pytest

from reindeer_scheduling.reindeer_impl import ReindeerImpl
from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError
from reindeer_scheduling.scheduling_result import SchedulingResult

dasher = ReindeerImpl("R-001", "Dasher", 42.5, False, True)


def test_should_be_successful_when_created_with_success():
    assert SchedulingResult.success([dasher]).is_success


def test_should_not_be_successful_when_created_with_failure():
    assert not SchedulingResult.failure("boom").is_success


def test_should_return_error_message_when_failed():
    assert SchedulingResult.failure("boom").error_message == "boom"


def test_should_return_formation_or_raise_when_successful():
    assert SchedulingResult.success([dasher]).get_formation_or_raise() == (dasher,)


def test_should_raise_from_get_formation_or_raise_when_failed():
    with pytest.raises(ReindeerSchedulingError):
        SchedulingResult.failure("boom").get_formation_or_raise()


def test_should_format_success_str():
    assert str(SchedulingResult.success([dasher])) == "SchedulingResult[SUCCESS, formation=1 reindeer]"
