from datetime import datetime, timedelta

from town.history.alarm import Alarm
from town.history.level import Level


class Escalation:
    def __init__(self, patience: timedelta):
        self._patience = patience

    def due(self, alarm: Alarm, now: datetime) -> bool:
        if alarm.level is not Level.RED or not alarm.never_signed():
            return False
        return alarm.red_since is not None and now > alarm.red_since + self._patience
