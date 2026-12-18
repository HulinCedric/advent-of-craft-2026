import type { IncidentBook } from "../history/incident-book.js";
import type { StationRegistry } from "../registry/station-registry.js";
import { ContactLog } from "./contact-log.js";
import type { Signal } from "./signal.js";

export class Receiver {
  private readonly contacts: ContactLog;

  constructor(private readonly book: IncidentBook, registry: StationRegistry) {
    this.contacts = new ContactLog(registry);
  }

  receive(signal: Signal): void {
    const station = signal.station;
    switch (signal.kind) {
      case "WATCH":
        if (this.contacts.record(signal)) this.book.report(station, "YELLOW", signal.at);
        break;
      case "TRIP":
        this.contacts.reset(station);
        this.book.report(station, "RED", signal.at);
        break;
      case "CLEAR":
        this.contacts.reset(station);
        this.book.close(station, signal.at);
        break;
    }
  }
}
