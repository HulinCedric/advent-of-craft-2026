from __future__ import annotations

import logging
from collections.abc import Sequence

from reindeer_scheduling.default_sleigh_position_assigner import DefaultSleighPositionAssigner
from reindeer_scheduling.reindeer import Reindeer
from reindeer_scheduling.reindeer_factory import ReindeerFactory
from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError
from reindeer_scheduling.scheduling_event import EventType, SchedulingEvent
from reindeer_scheduling.scheduling_event_publisher import SchedulingEventPublisher
from reindeer_scheduling.scheduling_result import SchedulingResult
from reindeer_scheduling.sleigh_position_assigner import SleighPositionAssigner

LOGGER = logging.getLogger(__name__)
_DEFAULT = object()


class ReindeerSchedulerService:
    """High-level service orchestrating the reindeer scheduling operation.

    Coordinates the various scheduling components (factory, calculator,
    assigner) to produce a final sleigh formation.
    """

    def __init__(self, position_assigner: SleighPositionAssigner | None | object = _DEFAULT,
                 event_publisher: SchedulingEventPublisher | None = None) -> None:
        if position_assigner is _DEFAULT:
            position_assigner = DefaultSleighPositionAssigner()
        if position_assigner is None:
            raise ValueError("PositionAssigner must not be null")
        self._position_assigner: SleighPositionAssigner = position_assigner  # type: ignore[assignment]
        # Nobody listens to these events yet, kept in case we need it.
        self._event_publisher = event_publisher if event_publisher is not None else SchedulingEventPublisher()

    def schedule_standard_team(self) -> SchedulingResult:
        """Schedules the standard team of nine reindeer."""
        LOGGER.info("Scheduling standard reindeer team...")
        team = ReindeerFactory.create_standard_team()
        return self._do_schedule(team)

    def schedule_team(self, reindeer: Sequence[Reindeer] | None) -> SchedulingResult:
        """Schedules a custom list of reindeer."""
        LOGGER.info("Scheduling custom team of size: %d", len(reindeer) if reindeer is not None else 0)
        return self._do_schedule(reindeer)

    def _do_schedule(self, reindeer: Sequence[Reindeer] | None) -> SchedulingResult:
        try:
            formation = self._position_assigner.assign_positions(reindeer)
            result = SchedulingResult.success(formation)
            self._event_publisher.publish(SchedulingEvent(EventType.SUCCESS, formation))
            LOGGER.info("Scheduling completed successfully. Formation size: %d", len(formation))
            return result
        except ReindeerSchedulingError as e:
            LOGGER.warning("Scheduling failed: %s", e)
            self._event_publisher.publish(SchedulingEvent(EventType.FAILED, None))
            return SchedulingResult.failure(str(e))
