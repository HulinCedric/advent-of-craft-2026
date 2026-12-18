from town.history.alarm import Alarm
from town.registry.settings import Settings
from town.registry.station_registry import StationRegistry
from town.telegraph.ticket import Ticket
from town.telegraph.ticket_printer import TicketPrinter


class Telegraph:
    def __init__(self, settings: Settings, registry: StationRegistry):
        self._enabled = settings.flag("telegraph.enabled")
        self._line = settings.text("telegraph.line")
        self._registry = registry
        self.printer = TicketPrinter()

    def send(self, alarm: Alarm) -> None:
        if not self._enabled:
            return
        code = self._registry.profile(alarm.station).code
        self.printer.print(Ticket(self._line, code, alarm.level.name, alarm.opened_at))
