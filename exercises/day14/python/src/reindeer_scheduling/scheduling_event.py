from __future__ import annotations

import time
from collections.abc import Sequence
from enum import Enum

from reindeer_scheduling.reindeer import Reindeer


class EventType(Enum):
    """Event type enumeration."""

    SUCCESS = "SUCCESS"
    FAILED = "FAILED"
    STARTED = "STARTED"


class SchedulingEvent:
    """Represents a scheduling event published during the scheduling lifecycle."""

    def __init__(self, event_type: EventType, formation: Sequence[Reindeer] | None) -> None:
        self.type = event_type
        self.formation: tuple[Reindeer, ...] = tuple(formation) if formation is not None else ()
        self.timestamp = int(time.time() * 1000)

    def __str__(self) -> str:
        return f"SchedulingEvent[type={self.type.value}, time={self.timestamp}]"
