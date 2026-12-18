import { BellTower } from "./bell/bell-tower.js";
import { Beat } from "./clock/beat.js";
import { Board } from "./desk/board.js";
import { Painter } from "./desk/painter.js";
import { Roster } from "./desk/roster.js";
import { Suppression } from "./desk/suppression.js";
import type { Tile } from "./desk/tile.js";
import { Switchboard } from "./dispatch/switchboard.js";
import type { Alarm } from "./history/alarm.js";
import { Escalation } from "./history/escalation.js";
import { IncidentBook } from "./history/incident-book.js";
import { Receiver } from "./intake/receiver.js";
import { KINDS } from "./intake/signal.js";
import { PermitOffice } from "./maintenance/permit-office.js";
import { Settings } from "./registry/settings.js";
import { StationRegistry } from "./registry/station-registry.js";
import { Topology } from "./registry/topology.js";
import { DutyCheck } from "./rota/duty-check.js";
import { Rota } from "./rota/rota.js";
import { stationNamed } from "./station.js";
import { Telegraph } from "./telegraph/telegraph.js";

export class ControlRoom {
  private readonly book: IncidentBook;
  private readonly painter: Painter;
  private readonly switchboard: Switchboard;
  private readonly duty: DutyCheck;

  constructor(settings: Settings = Settings.load(), registry: StationRegistry = StationRegistry.load()) {
    this.book = new IncidentBook(registry);
    const roster = new Roster();
    const permits = new PermitOffice(settings.durationMs("permit.length"));
    const receiver = new Receiver(this.book, registry);
    const bell = new BellTower(roster, new Escalation(settings.durationMs("watch.unsigned.red")), registry, settings);
    const board = new Board(this.book, roster, new Suppression(permits, new Topology(registry), this.book), bell);
    this.painter = new Painter(board, new Beat(settings.durationMs("board.refresh")));
    this.duty = new DutyCheck(Rota.load(settings.text("rota.file")));
    const telegraph = new Telegraph(settings, registry);
    this.book.onOpening((alarm) => telegraph.send(alarm));

    this.switchboard = new Switchboard()
      .on("SHIFT", (at, name) => { roster.handOverTo(name); this.duty.signedIn(at, name); })
      .on("OFF", (at) => { roster.standDown(); this.duty.leftDesk(at); })
      .on("WORK", (at, station) => permits.issue(stationNamed(station), at))
      .on("END", (_, station) => permits.withdraw(stationNamed(station)))
      .on("ACK", (at, station) => this.book.sign(stationNamed(station), at));
    for (const kind of KINDS) {
      this.switchboard.on(kind, (at, station) => receiver.receive({ at, station: stationNamed(station), kind }));
    }
  }

  accept(time: Date, action: string, subject: string): void {
    this.painter.before(time);
    this.switchboard.route(time, action, subject);
  }

  screen(at: Date): readonly Tile[] {
    return this.painter.at(at).tiles;
  }

  ledger(): Alarm[] {
    return this.book.ledger();
  }

  dutyRemarks(): string[] {
    return this.duty.remarks();
  }
}
