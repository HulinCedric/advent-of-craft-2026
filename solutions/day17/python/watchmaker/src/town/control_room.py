from datetime import datetime

from town.bell.bell_tower import BellTower
from town.clock.beat import Beat
from town.desk.board import Board
from town.desk.painter import Painter
from town.desk.roster import Roster
from town.desk.suppression import Suppression
from town.desk.tile import Tile
from town.dispatch.switchboard import Switchboard
from town.history.alarm import Alarm
from town.history.escalation import Escalation
from town.history.incident_book import IncidentBook
from town.intake.receiver import Receiver
from town.intake.signal import Kind, Signal
from town.maintenance.permit_office import PermitOffice
from town.registry.settings import Settings
from town.registry.station_registry import StationRegistry
from town.registry.topology import Topology
from town.rota.duty_check import DutyCheck
from town.rota.rota import Rota
from town.station import Station
from town.telegraph.telegraph import Telegraph


class ControlRoom:
    def __init__(self, settings: Settings | None = None, registry: StationRegistry | None = None):
        settings = settings or Settings.load()
        registry = registry or StationRegistry.load()
        self._book = IncidentBook(registry)
        roster = Roster()
        permits = PermitOffice(settings.duration("permit.length"))
        receiver = Receiver(self._book, registry)
        bell = BellTower(roster, Escalation(settings.duration("watch.unsigned.red")), registry, settings)
        board = Board(self._book, roster, Suppression(permits, Topology(registry), self._book), bell)
        self._painter = Painter(board, Beat(settings.duration("board.refresh")))
        self._duty = DutyCheck(Rota.load(settings.text("rota.file")))
        self._book.on_opening(Telegraph(settings, registry).send)

        def shift(at: datetime, name: str) -> None:
            roster.hand_over_to(name)
            self._duty.signed_in(at, name)

        def off(at: datetime, _: str) -> None:
            roster.stand_down()
            self._duty.left_desk(at)

        self._switchboard = (Switchboard()
                             .on("SHIFT", shift)
                             .on("OFF", off)
                             .on("WORK", lambda at, station: permits.issue(Station.named(station), at))
                             .on("END", lambda at, station: permits.withdraw(Station.named(station)))
                             .on("ACK", lambda at, station: self._book.sign(Station.named(station), at)))
        for kind in Kind:
            self._switchboard.on(kind.name, lambda at, station, kind=kind:
                                 receiver.receive(Signal(at, Station.named(station), kind)))

    def accept(self, time: datetime, action: str, subject: str) -> None:
        self._painter.before(time)
        self._switchboard.route(time, action, subject)

    def screen(self, at: datetime) -> list[Tile]:
        return self._painter.at(at).tiles

    def ledger(self) -> list[Alarm]:
        return self._book.ledger()

    def duty_remarks(self) -> list[str]:
        return self._duty.remarks()
