import pytest

from reindeer_scheduling.reindeer_builder import ReindeerBuilder
from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError


def test_should_build_reindeer_with_identifier():
    reindeer = ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build()
    assert reindeer.identifier == "R-001"


def test_should_build_reindeer_with_name():
    reindeer = ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build()
    assert reindeer.name == "Dasher"


def test_should_build_reindeer_with_speed_rating():
    reindeer = ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build()
    assert reindeer.speed_rating == 42.5


def test_should_not_be_lead_reindeer_by_default():
    reindeer = ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Dasher").with_speed_rating(42.5).build()
    assert not reindeer.is_lead_reindeer


def test_should_mark_as_lead_reindeer():
    reindeer = (ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Rudolph")
                .with_speed_rating(55.0).as_lead_reindeer().build())
    assert reindeer.is_lead_reindeer


def test_should_mark_as_unfit_for_duty():
    reindeer = (ReindeerBuilder.a_reindeer().with_identifier("R-001").with_name("Dasher")
                .with_speed_rating(42.5).unfit_for_duty().build())
    assert not reindeer.is_fit_for_duty


def test_should_return_same_builder_for_chaining():
    builder = ReindeerBuilder.a_reindeer()
    assert builder.with_name("Dasher") is builder


def test_should_wrap_validation_error_when_name_is_missing():
    builder = ReindeerBuilder.a_reindeer().with_identifier("R-001").with_speed_rating(42.5)
    with pytest.raises(ReindeerSchedulingError):
        builder.build()
