package town;

import java.time.Instant;
import java.util.List;
import town.bell.BellTower;
import town.clock.Beat;
import town.desk.Board;
import town.desk.Painter;
import town.desk.Roster;
import town.desk.Suppression;
import town.desk.Tile;
import town.dispatch.Switchboard;
import town.history.Alarm;
import town.history.Escalation;
import town.history.IncidentBook;
import town.intake.Receiver;
import town.intake.Signal;
import town.maintenance.PermitOffice;
import town.registry.Settings;
import town.registry.StationRegistry;
import town.registry.Topology;
import town.rota.DutyCheck;
import town.rota.Rota;
import town.telegraph.Telegraph;

public final class ControlRoom {
    private final IncidentBook book;
    private final Painter painter;
    private final Switchboard switchboard;
    private final DutyCheck duty;

    public ControlRoom() {
        this(Settings.load(), StationRegistry.load());
    }

    ControlRoom(Settings settings, StationRegistry registry) {
        book = new IncidentBook(registry);
        var roster = new Roster();
        var permits = new PermitOffice(settings.duration("permit.length"));
        var receiver = new Receiver(book, registry);
        var bell = new BellTower(roster, new Escalation(settings.duration("watch.unsigned.red")), registry, settings);
        var board = new Board(book, roster, new Suppression(permits, new Topology(registry), book), bell);
        painter = new Painter(board, new Beat(settings.duration("board.refresh")));
        duty = new DutyCheck(Rota.load(settings.text("rota.file")));
        book.onOpening(new Telegraph(settings, registry)::send);

        switchboard = new Switchboard()
                .on("SHIFT", (at, name) -> { roster.handOverTo(name); duty.signedIn(at, name); })
                .on("OFF", (at, none) -> { roster.standDown(); duty.leftDesk(at); })
                .on("WORK", (at, station) -> permits.issue(Station.valueOf(station), at))
                .on("END", (at, station) -> permits.withdraw(Station.valueOf(station)))
                .on("ACK", (at, station) -> book.sign(Station.valueOf(station), at));
        for (Signal.Kind kind : Signal.Kind.values()) {
            switchboard.on(kind.name(), (at, station) -> receiver.receive(new Signal(at, Station.valueOf(station), kind)));
        }
    }

    public void accept(Instant time, String action, String subject) {
        painter.before(time);
        switchboard.route(time, action, subject);
    }

    public List<Tile> screen(Instant at) {
        return painter.at(at).tiles();
    }

    public List<Alarm> ledger() {
        return book.ledger();
    }

    public List<String> dutyRemarks() {
        return duty.remarks();
    }
}
