from town.history.incident_book import IncidentBook
from town.history.level import Level
from town.intake.contact_log import ContactLog
from town.intake.signal import Kind, Signal
from town.registry.station_registry import StationRegistry


class Receiver:
    def __init__(self, book: IncidentBook, registry: StationRegistry):
        self._book = book
        self._contacts = ContactLog(registry)

    def receive(self, signal: Signal) -> None:
        station = signal.station
        match signal.kind:
            case Kind.WATCH:
                if self._contacts.record(signal):
                    self._book.report(station, Level.YELLOW, signal.at)
            case Kind.TRIP:
                self._contacts.reset(station)
                self._book.report(station, Level.RED, signal.at)
            case Kind.CLEAR:
                self._contacts.reset(station)
                self._book.close(station, signal.at)
