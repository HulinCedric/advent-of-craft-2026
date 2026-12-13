package christmastown.scheduling

import scala.collection.mutable.ListBuffer

class SchedulingEventPublisherSuite extends munit.FunSuite:

  test("should deliver event to registered listener") {
    val publisher = SchedulingEventPublisher()
    val received = ListBuffer.empty[SchedulingEvent]
    publisher.registerListener(event => received += event)
    val event = SchedulingEvent(EventType.Success, Seq.empty)
    publisher.publish(event)
    assertEquals(received.toList, List(event))
  }

  test("should deliver event to every listener") {
    val publisher = SchedulingEventPublisher()
    val received = ListBuffer.empty[SchedulingEvent]
    val other = ListBuffer.empty[SchedulingEvent]
    publisher.registerListener(event => received += event)
    publisher.registerListener(event => other += event)
    publisher.publish(SchedulingEvent(EventType.Success, Seq.empty))
    assertEquals(received.size, 1)
    assertEquals(other.size, 1)
  }

  test("should keep delivering when one listener fails") {
    val publisher = SchedulingEventPublisher()
    val received = ListBuffer.empty[SchedulingEvent]
    publisher.registerListener(_ => throw IllegalStateException("listener down"))
    publisher.registerListener(event => received += event)
    publisher.publish(SchedulingEvent(EventType.Failed, null))
    assertEquals(received.size, 1)
  }

  test("should publish without listeners") {
    val publisher = SchedulingEventPublisher()
    val received = ListBuffer.empty[SchedulingEvent]
    publisher.publish(SchedulingEvent(EventType.Started, null))
    assert(received.isEmpty)
  }
