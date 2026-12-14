from collections.abc import Callable
from datetime import datetime, timedelta

from sleigh_team.model import Reindeer

MAX_FLIGHT_TIME = timedelta(hours=8)
REST_WINDOW = timedelta(hours=24)


class ReindeerFitness:
    def __init__(self, clock: Callable[[], datetime]):
        self._clock = clock

    def can_fly(self, reindeer: Reindeer) -> bool:
        return reindeer.healthy and not self._needs_rest(reindeer)

    def _needs_rest(self, reindeer: Reindeer) -> bool:
        return self._flight_time_in_rest_window(reindeer) > MAX_FLIGHT_TIME

    def _flight_time_in_rest_window(self, reindeer: Reindeer) -> timedelta:
        now = self._clock()
        window_start = now - REST_WINDOW
        return sum((flight.time_within(window_start, now) for flight in reindeer.flights), timedelta(0))
