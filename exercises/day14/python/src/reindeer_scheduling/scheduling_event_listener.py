from __future__ import annotations

from typing import Protocol

from reindeer_scheduling.scheduling_event import SchedulingEvent


class SchedulingEventListener(Protocol):
    """Listener for scheduling events."""

    def __call__(self, event: SchedulingEvent) -> None:
        """Handles a scheduling event."""
