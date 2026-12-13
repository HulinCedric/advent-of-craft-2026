package com.christmastown.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SchedulingEventPublisherTest {

    private val publisher = SchedulingEventPublisher()
    private val received = mutableListOf<SchedulingEvent>()

    @Test
    fun shouldDeliverEventToRegisteredListener() {
        publisher.registerListener { received.add(it) }
        val event = SchedulingEvent(SchedulingEvent.EventType.SUCCESS, emptyList())
        publisher.publish(event)
        assertEquals(listOf(event), received)
    }

    @Test
    fun shouldDeliverEventToEveryListener() {
        val other = mutableListOf<SchedulingEvent>()
        publisher.registerListener { received.add(it) }
        publisher.registerListener { other.add(it) }
        publisher.publish(SchedulingEvent(SchedulingEvent.EventType.SUCCESS, emptyList()))
        assertEquals(1, received.size)
        assertEquals(1, other.size)
    }

    @Test
    fun shouldKeepDeliveringWhenOneListenerFails() {
        publisher.registerListener { throw IllegalStateException("listener down") }
        publisher.registerListener { received.add(it) }
        publisher.publish(SchedulingEvent(SchedulingEvent.EventType.FAILED, null))
        assertEquals(1, received.size)
    }

    @Test
    fun shouldPublishWithoutListeners() {
        publisher.publish(SchedulingEvent(SchedulingEvent.EventType.STARTED, null))
        assertTrue(received.isEmpty())
    }
}
