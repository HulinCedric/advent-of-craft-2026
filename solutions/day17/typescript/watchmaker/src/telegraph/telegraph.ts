import type { Alarm } from "../history/alarm.js";
import type { Settings } from "../registry/settings.js";
import type { StationRegistry } from "../registry/station-registry.js";
import { Ticket } from "./ticket.js";
import { TicketPrinter } from "./ticket-printer.js";

export class Telegraph {
  readonly printer = new TicketPrinter();
  private readonly enabled: boolean;
  private readonly line: string;

  constructor(settings: Settings, private readonly registry: StationRegistry) {
    this.enabled = settings.flag("telegraph.enabled");
    this.line = settings.text("telegraph.line");
  }

  send(alarm: Alarm): void {
    if (!this.enabled) return;
    const code = this.registry.profile(alarm.station).code;
    this.printer.print(new Ticket(this.line, code, alarm.level, alarm.openedAt));
  }
}
