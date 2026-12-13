package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulingEventPublisherTest {

    private final SchedulingEventPublisher publisher = new SchedulingEventPublisher();
    private final List<SchedulingEvent> received = new ArrayList<>();

    @Test
    void shouldDeliverEventToRegisteredListener() {
        publisher.registerListener(received::add);
        SchedulingEvent event = new SchedulingEvent(SchedulingEvent.EventType.SUCCESS, List.of());

        publisher.publish(event);

        assertEquals(List.of(event), received);
    }

    @Test
    void shouldDeliverEventToEveryListener() {
        List<SchedulingEvent> other = new ArrayList<>();
        publisher.registerListener(received::add);
        publisher.registerListener(other::add);

        publisher.publish(new SchedulingEvent(SchedulingEvent.EventType.SUCCESS, List.of()));

        assertEquals(1, received.size());
        assertEquals(1, other.size());
    }

    @Test
    void shouldKeepDeliveringWhenOneListenerFails() {
        publisher.registerListener(event -> {
            throw new IllegalStateException("listener down");
        });
        publisher.registerListener(received::add);

        publisher.publish(new SchedulingEvent(SchedulingEvent.EventType.FAILED, null));

        assertEquals(1, received.size());
    }

    @Test
    void shouldPublishWithoutListeners() {
        publisher.publish(new SchedulingEvent(SchedulingEvent.EventType.STARTED, null));
        assertTrue(received.isEmpty());
    }
}
