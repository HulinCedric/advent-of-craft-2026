package com.christmastown.scheduling

import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger

/**
 * Publishes scheduling events to registered listeners.
 *
 * Thread-safe event distribution mechanism for the scheduling domain.
 *
 * Not used at the moment: no listener is registered anywhere in the application.
 * Kept in case we need it.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class SchedulingEventPublisher {

    private val listeners = CopyOnWriteArrayList<SchedulingEventListener>()

    /** Registers a listener for scheduling events. */
    fun registerListener(listener: SchedulingEventListener?) {
        requireNotNull(listener) { "Listener must not be null" }
        listeners.add(listener)
    }

    /** Unregisters a listener. */
    fun unregisterListener(listener: SchedulingEventListener) {
        listeners.remove(listener)
    }

    /** Publishes an event to all registered listeners. */
    fun publish(event: SchedulingEvent) {
        LOGGER.fine("Publishing event: $event")
        for (listener in listeners) {
            try {
                listener.onEvent(event)
            } catch (e: Exception) {
                LOGGER.warning("Listener failed to handle event: ${e.message}")
            }
        }
    }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(SchedulingEventPublisher::class.java.name)
    }
}
