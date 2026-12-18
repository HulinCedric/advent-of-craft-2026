import { STATIONS, type Station, stationNamed } from "../station.js";
import { resource } from "./resources.js";
import type { StationProfile } from "./station-profile.js";

export class StationRegistry {
  static readonly FILE = "stations.tsv";

  private constructor(private readonly profiles: Map<Station, StationProfile>) {}

  static load(): StationRegistry {
    const text = resource(StationRegistry.FILE);
    if (text === undefined) throw new Error(`Missing ${StationRegistry.FILE} in the resources`);
    const found = new Map<Station, StationProfile>();
    for (const line of text.split(/\r?\n/)) {
      if (!line.trim() || line.startsWith("#")) continue;
      const profile = StationRegistry.parse(line);
      found.set(profile.station, profile);
    }
    const profiles = new Map<Station, StationProfile>();
    for (const station of STATIONS) {
      const profile = found.get(station);
      if (!profile) throw new Error(`No profile for ${station}`);
      profiles.set(station, profile);
    }
    return new StationRegistry(profiles);
  }

  private static parse(line: string): StationProfile {
    const cells = line.trim().split(/\s+/);
    if (cells.length !== 7) throw new Error(`Expected 7 columns: ${line}`);
    return {
      station: stationNamed(cells[0]),
      intakeMs: Number(cells[1]) * 1000,
      holdMs: cells[2] === "-" ? undefined : Number(cells[2]) * 1000,
      feeds: cells[3] === "-" ? undefined : stationNamed(cells[3]),
      code: cells[4],
      peal: cells[5],
      since: Number(cells[6]),
    };
  }

  profile(station: Station): StationProfile {
    return this.profiles.get(station)!;
  }

  all(): StationProfile[] {
    return [...this.profiles.values()];
  }

  byCode(code: string): Station | undefined {
    return this.all().find((profile) => profile.code === code)?.station;
  }
}
