import type { StationRegistry } from "../registry/station-registry.js";
import type { Kind, Signal } from "./signal.js";

const KIND_BY_LETTER: Record<string, Kind> = { W: "WATCH", T: "TRIP", C: "CLEAR" };

export class WireDecoder {
  constructor(private readonly registry: StationRegistry) {}

  decode(at: Date, wire: string): Signal | undefined {
    const parts = wire.trim().split(/[-/ ]/);
    if (parts.length !== 2) return undefined;
    const kind = KIND_BY_LETTER[parts[1]];
    if (kind === undefined) return undefined;
    const station = this.registry.byCode(parts[0]);
    return station === undefined ? undefined : { at, station, kind };
  }
}
