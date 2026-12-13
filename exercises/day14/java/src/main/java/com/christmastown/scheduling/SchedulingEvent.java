package com.christmastown.scheduling;

import java.util.Collections;
import java.util.List;

/**
 * Represents a scheduling event published during the scheduling lifecycle.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class SchedulingEvent {

    /**
     * Event type enumeration.
     */
    public enum EventType {
        SUCCESS,
        FAILED,
        STARTED
    }

    private final EventType type;
    private final List<Reindeer> formation;
    private final long timestamp;

    /**
     * Constructs a new event.
     *
     * @param type      the event type
     * @param formation the formation at time of event (may be null)
     */
    public SchedulingEvent(EventType type, List<Reindeer> formation) {
        this.type = type;
        this.formation = formation != null ? Collections.unmodifiableList(formation) : Collections.emptyList();
        this.timestamp = System.currentTimeMillis();
    }

    public EventType getType() {
        return type;
    }

    public List<Reindeer> getFormation() {
        return formation;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "SchedulingEvent[type=" + type + ", time=" + timestamp + "]";
    }
}
