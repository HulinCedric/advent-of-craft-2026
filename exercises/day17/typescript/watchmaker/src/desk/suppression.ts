import type { Alarm } from "../history/alarm.js";
import type { IncidentBook } from "../history/incident-book.js";
import type { PermitOffice } from "../maintenance/permit-office.js";
import type { Topology } from "../registry/topology.js";

export class Suppression {
  constructor(
    private readonly permits: PermitOffice,
    private readonly topology: Topology,
    private readonly book: IncidentBook,
  ) {}

  hides(alarm: Alarm, at: Date): boolean {
    if (alarm.level === "RED") return false;
    if (this.permits.covers(alarm.station, at)) return true;
    const supplier = this.topology.supplierOf(alarm.station);
    return supplier !== undefined && this.book.open(supplier)?.level === "RED";
  }
}
