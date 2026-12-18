from datetime import datetime, timedelta

from town.maintenance.permit import Permit
from town.station import Station


class PermitOffice:
    def __init__(self, length: timedelta):
        self._length = length
        self._permits: dict[Station, Permit] = {}

    def issue(self, station: Station, at: datetime) -> None:
        self._permits[station] = Permit(station, at, at + self._length)

    def withdraw(self, station: Station) -> None:
        self._permits.pop(station, None)

    def covers(self, station: Station, at: datetime) -> bool:
        permit = self._permits.get(station)
        return permit is not None and permit.valid(at)
