package com.christmastown.scheduling

/**
 * Listener interface for scheduling events.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
fun interface SchedulingEventListener {

    /** Handles a scheduling event. */
    fun onEvent(event: SchedulingEvent)
}
