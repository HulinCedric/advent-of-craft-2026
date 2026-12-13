from reindeer_scheduling.scheduling_event import EventType, SchedulingEvent
from reindeer_scheduling.scheduling_event_publisher import SchedulingEventPublisher


def test_should_deliver_event_to_registered_listener():
    publisher, received = SchedulingEventPublisher(), []
    publisher.register_listener(received.append)
    event = SchedulingEvent(EventType.SUCCESS, [])
    publisher.publish(event)
    assert received == [event]


def test_should_deliver_event_to_every_listener():
    publisher, received, other = SchedulingEventPublisher(), [], []
    publisher.register_listener(received.append)
    publisher.register_listener(other.append)
    publisher.publish(SchedulingEvent(EventType.SUCCESS, []))
    assert len(received) == 1
    assert len(other) == 1


def test_should_keep_delivering_when_one_listener_fails():
    publisher, received = SchedulingEventPublisher(), []

    def failing(event):
        raise RuntimeError("listener down")

    publisher.register_listener(failing)
    publisher.register_listener(received.append)
    publisher.publish(SchedulingEvent(EventType.FAILED, None))
    assert len(received) == 1


def test_should_publish_without_listeners():
    publisher, received = SchedulingEventPublisher(), []
    publisher.publish(SchedulingEvent(EventType.STARTED, None))
    assert received == []
