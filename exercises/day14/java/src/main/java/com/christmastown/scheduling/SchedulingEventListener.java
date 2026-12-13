package com.christmastown.scheduling;

/**
 * Listener interface for scheduling events.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
@FunctionalInterface
public interface SchedulingEventListener {

    /**
     * Handles a scheduling event.
     *
     * @param event the event to handle
     */
    void onEvent(SchedulingEvent event);
}
