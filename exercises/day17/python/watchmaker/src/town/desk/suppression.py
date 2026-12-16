from datetime import datetime

from town.history.alarm import Alarm
from town.history.incident_book import IncidentBook
from town.history.level import Level
from town.maintenance.permit_office import PermitOffice
from town.registry.topology import Topology


class Suppression:
    def __init__(self, permits: PermitOffice, topology: Topology, book: IncidentBook):
        self._permits = permits
        self._topology = topology
        self._book = book

    def hides(self, alarm: Alarm, at: datetime) -> bool:
        if alarm.level is Level.RED:
            return False
        if self._permits.covers(alarm.station, at):
            return True
        supplier = self._topology.supplier_of(alarm.station)
        supplier_alarm = self._book.open(supplier) if supplier is not None else None
        return supplier_alarm is not None and supplier_alarm.level is Level.RED
