import pytest

from reindeer_scheduling.default_sleigh_position_assigner import DefaultSleighPositionAssigner
from reindeer_scheduling.reindeer_builder import ReindeerBuilder
from reindeer_scheduling.reindeer_factory import ReindeerFactory
from reindeer_scheduling.reindeer_scheduler_service import ReindeerSchedulerService
from reindeer_scheduling.scheduling_event import EventType
from reindeer_scheduling.scheduling_event_publisher import SchedulingEventPublisher


@pytest.fixture
def events():
    return []


@pytest.fixture
def service(events):
    publisher = SchedulingEventPublisher()
    publisher.register_listener(events.append)
    return ReindeerSchedulerService(DefaultSleighPositionAssigner(), publisher)


def reindeer(name, speed):
    return ReindeerBuilder.a_reindeer().with_identifier(f"R-{name}").with_name(name).with_speed_rating(speed).build()


def rudolph(speed):
    return (ReindeerBuilder.a_reindeer().with_identifier("R-Rudolph").with_name("Rudolph")
            .with_speed_rating(speed).as_lead_reindeer().build())


def unfit(name, speed):
    return (ReindeerBuilder.a_reindeer().with_identifier(f"R-{name}").with_name(name)
            .with_speed_rating(speed).unfit_for_duty().build())


def names(result):
    return [r.name for r in result.formation]


def test_should_place_rudolph_in_lead_even_when_he_is_not_the_fastest(service):
    result = service.schedule_team([reindeer("Comet", 44.1), rudolph(30.0)])
    assert names(result)[0] == "Rudolph"


def test_should_place_the_others_fastest_first(service):
    result = service.schedule_team(
        [reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5)])
    assert names(result) == ["Rudolph", "Comet", "Dasher", "Vixen"]


def test_should_leave_unfit_reindeer_out_of_the_formation(service):
    result = service.schedule_team([rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)])
    assert names(result) == ["Rudolph", "Dasher"]


def test_should_refuse_a_team_of_one(service):
    assert not service.schedule_team([rudolph(55.0)]).is_success


def test_should_refuse_a_team_of_ten(service):
    team = [*ReindeerFactory.create_standard_team(), reindeer("Olive", 38.0)]
    assert not service.schedule_team(team).is_success


def test_should_refuse_a_team_with_fewer_than_two_fit_reindeer(service):
    assert not service.schedule_team([rudolph(55.0), unfit("Comet", 44.1)]).is_success


def test_should_schedule_standard_team_successfully(service):
    assert service.schedule_standard_team().is_success


def test_should_schedule_standard_team_of_nine(service):
    assert len(service.schedule_standard_team().formation) == 9


def test_should_return_error_message_when_team_is_too_small(service):
    result = service.schedule_team([rudolph(55.0)])
    assert result.error_message == "Team size must be between 2 and 9, got: 1"


def test_should_publish_success_event_when_scheduling_succeeds(service, events):
    service.schedule_standard_team()
    assert events[0].type == EventType.SUCCESS


def test_should_publish_failed_event_when_scheduling_fails(service, events):
    service.schedule_team([rudolph(55.0)])
    assert events[0].type == EventType.FAILED


def test_should_return_failure_for_none_team(service):
    assert not service.schedule_team(None).is_success


def test_should_reject_none_position_assigner():
    with pytest.raises(ValueError):
        ReindeerSchedulerService(None, SchedulingEventPublisher())
