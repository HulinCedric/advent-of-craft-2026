package com.christmastown.scheduling;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

/**
 * Publishes scheduling events to registered listeners.
 * <p>
 * Thread-safe event distribution mechanism for the scheduling domain.
 * </p>
 * <p>
 * Not used at the moment: no listener is registered anywhere in the application.
 * Kept in case we need it.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class SchedulingEventPublisher {

    private static final Logger LOGGER = Logger.getLogger(SchedulingEventPublisher.class.getName());

    private final List<SchedulingEventListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Registers a listener for scheduling events.
     *
     * @param listener the listener to register
     */
    public void registerListener(SchedulingEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener must not be null");
        }
        listeners.add(listener);
    }

    /**
     * Unregisters a listener.
     *
     * @param listener the listener to remove
     */
    public void unregisterListener(SchedulingEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Publishes an event to all registered listeners.
     *
     * @param event the event to publish
     */
    public void publish(SchedulingEvent event) {
        LOGGER.fine("Publishing event: " + event);
        for (SchedulingEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                LOGGER.warning("Listener failed to handle event: " + e.getMessage());
            }
        }
    }
}
