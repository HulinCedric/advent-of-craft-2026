from __future__ import annotations

import logging
import threading

from reindeer_scheduling.scheduling_event import SchedulingEvent
from reindeer_scheduling.scheduling_event_listener import SchedulingEventListener

LOGGER = logging.getLogger(__name__)


class SchedulingEventPublisher:
    """Publishes scheduling events to registered listeners.

    Thread-safe event distribution mechanism for the scheduling domain.

    Not used at the moment: no listener is registered anywhere in the application.
    Kept in case we need it.
    """

    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._listeners: list[SchedulingEventListener] = []

    def register_listener(self, listener: SchedulingEventListener | None) -> None:
        """Registers a listener for scheduling events."""
        if listener is None:
            raise ValueError("Listener must not be null")
        with self._lock:
            self._listeners.append(listener)

    def unregister_listener(self, listener: SchedulingEventListener) -> None:
        """Unregisters a listener."""
        with self._lock:
            if listener in self._listeners:
                self._listeners.remove(listener)

    def publish(self, event: SchedulingEvent) -> None:
        """Publishes an event to all registered listeners."""
        LOGGER.debug("Publishing event: %s", event)
        with self._lock:
            snapshot = list(self._listeners)
        for listener in snapshot:
            try:
                listener(event)
            except Exception as e:  # noqa: BLE001
                LOGGER.warning("Listener failed to handle event: %s", e)
