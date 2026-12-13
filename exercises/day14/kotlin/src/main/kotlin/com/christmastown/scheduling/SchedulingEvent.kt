package com.christmastown.scheduling

import java.util.Collections

/**
 * Represents a scheduling event published during the scheduling lifecycle.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class SchedulingEvent(
    val type: EventType,
    formation: List<Reindeer>?,
) {

    /** Event type enumeration. */
    enum class EventType {
        SUCCESS,
        FAILED,
        STARTED,
    }

    /** The formation at time of event (empty when none). */
    val formation: List<Reindeer> = formation?.let { Collections.unmodifiableList(it) } ?: emptyList()

    val timestamp: Long = System.currentTimeMillis()

    override fun toString(): String = "SchedulingEvent[type=$type, time=$timestamp]"
}
