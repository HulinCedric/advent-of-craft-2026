import type { Station } from "../station.js";
import type { StationRegistry } from "./station-registry.js";

export class Topology {
  private readonly suppliers = new Map<Station, Station>();

  constructor(registry: StationRegistry) {
    for (const profile of registry.all()) {
      if (profile.feeds !== undefined) this.suppliers.set(profile.feeds, profile.station);
    }
  }

  supplierOf(station: Station): Station | undefined {
    return this.suppliers.get(station);
  }
}
