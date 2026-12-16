import { STATIONS, type Station } from "../station.js";
import type { StationRegistry } from "../registry/station-registry.js";
import { Alarm } from "./alarm.js";
import type { Level } from "./level.js";
import { STANDARD_HOLD_MS, Signature } from "./signature.js";

export class IncidentBook {
  private readonly current = new Map<Station, Alarm>();
  private readonly entries: Alarm[] = [];
  private readonly openings: ((alarm: Alarm) => void)[] = [];

  constructor(private readonly registry: StationRegistry) {}

  onOpening(listener: (alarm: Alarm) => void): void {
    this.openings.push(listener);
  }

  report(station: Station, level: Level, at: Date): void {
    const alarm = this.current.get(station);
    if (alarm === undefined) {
      const opened = new Alarm(station, level, at);
      this.entries.push(opened);
      this.current.set(station, opened);
      for (const listener of this.openings) listener(opened);
    } else {
      alarm.raise(level, at);
    }
  }

  sign(station: Station, at: Date): void {
    const hold = this.registry.profile(station).holdMs ?? STANDARD_HOLD_MS;
    this.open(station)?.sign(new Signature(at, hold));
  }

  close(station: Station, at: Date): void {
    const alarm = this.current.get(station);
    this.current.delete(station);
    alarm?.close(at);
  }

  open(station: Station): Alarm | undefined {
    return this.current.get(station);
  }

  openAlarms(): Alarm[] {
    return STATIONS.flatMap((station) => this.current.get(station) ?? []);
  }

  ledger(): Alarm[] {
    return [...this.entries];
  }
}
