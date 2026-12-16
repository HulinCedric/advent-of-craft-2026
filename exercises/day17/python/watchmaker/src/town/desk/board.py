from datetime import datetime

from town.bell.bell_tower import CALLSIGN, BellTower
from town.desk.roster import Roster
from town.desk.suppression import Suppression
from town.desk.tile import Tile
from town.history.alarm import Alarm
from town.history.incident_book import IncidentBook


class Board:
    def __init__(self, book: IncidentBook, roster: Roster, suppression: Suppression, bell: BellTower):
        self._book = book
        self._roster = roster
        self._suppression = suppression
        self._bell = bell

    def paint(self, at: datetime) -> list[Tile]:
        showing = [alarm for alarm in self._book.open_alarms()
                   if not alarm.is_signed(at) and not self._suppression.hides(alarm, at)]
        tiles = []
        for alarm in sorted(showing, key=lambda alarm: alarm.opened_at):
            name = self._recipient(alarm, at)
            if name is not None:
                tiles.append(Tile(alarm.station, alarm.level, name))
        return tiles

    def _recipient(self, alarm: Alarm, at: datetime) -> str | None:
        if self._bell.rings(alarm, at):
            return CALLSIGN
        return self._roster.clerk()
