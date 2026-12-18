package town

import java.time.Instant
import town.bell.BellTower
import town.clock.Beat
import town.desk.Board
import town.desk.Painter
import town.desk.Roster
import town.desk.Suppression
import town.desk.Tile
import town.dispatch.Switchboard
import town.history.Alarm
import town.history.Escalation
import town.history.IncidentBook
import town.intake.Receiver
import town.intake.Signal
import town.maintenance.PermitOffice
import town.registry.Settings
import town.registry.StationRegistry
import town.registry.Topology
import town.rota.DutyCheck
import town.rota.Rota
import town.telegraph.Telegraph

class ControlRoom internal constructor(settings: Settings, registry: StationRegistry) {
    private val book = IncidentBook(registry)
    private val painter: Painter
    private val switchboard: Switchboard
    private val duty = DutyCheck(Rota.load(settings.text("rota.file")))

    constructor() : this(Settings.load(), StationRegistry.load())

    init {
        val roster = Roster()
        val permits = PermitOffice(settings.duration("permit.length"))
        val receiver = Receiver(book, registry)
        val bell = BellTower(roster, Escalation(settings.duration("watch.unsigned.red")), registry, settings)
        val board = Board(book, roster, Suppression(permits, Topology(registry), book), bell)
        painter = Painter(board, Beat(settings.duration("board.refresh")))
        book.onOpening(Telegraph(settings, registry)::send)

        switchboard = Switchboard()
            .on("SHIFT") { at, name -> roster.handOverTo(name); duty.signedIn(at, name) }
            .on("OFF") { at, _ -> roster.standDown(); duty.leftDesk(at) }
            .on("WORK") { at, station -> permits.issue(Station.valueOf(station), at) }
            .on("END") { _, station -> permits.withdraw(Station.valueOf(station)) }
            .on("ACK") { at, station -> book.sign(Station.valueOf(station), at) }
        Signal.Kind.entries.forEach { kind ->
            switchboard.on(kind.name) { at, station -> receiver.receive(Signal(at, Station.valueOf(station), kind)) }
        }
    }

    fun accept(time: Instant, action: String, subject: String) {
        painter.before(time)
        switchboard.route(time, action, subject)
    }

    fun screen(at: Instant): List<Tile> = painter.at(at).tiles

    fun ledger(): List<Alarm> = book.ledger()

    fun dutyRemarks(): List<String> = duty.remarks()
}
