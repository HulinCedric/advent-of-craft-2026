import type { StationRegistry } from "../registry/station-registry.js";
import type { Station } from "../station.js";
import type { Signal } from "./signal.js";

export class ContactLog {
  private readonly readings = new Map<Station, Date>();

  constructor(private readonly registry: StationRegistry) {}

  record(signal: Signal): boolean {
    const first = this.readings.get(signal.station);
    this.readings.set(signal.station, signal.at);
    const windowMs = this.registry.profile(signal.station).intakeMs;
    if (first === undefined || signal.at.getTime() > first.getTime() + windowMs) {
      return false;
    }
    this.reset(signal.station);
    return true;
  }

  reset(station: Station): void {
    this.readings.delete(station);
  }
}
