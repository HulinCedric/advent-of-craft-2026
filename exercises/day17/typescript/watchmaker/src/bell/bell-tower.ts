import type { Roster } from "../desk/roster.js";
import type { Alarm } from "../history/alarm.js";
import type { Escalation } from "../history/escalation.js";
import type { Settings } from "../registry/settings.js";
import type { StationRegistry } from "../registry/station-registry.js";
import type { Station } from "../station.js";
import { Peal } from "./peal.js";

export class BellTower {
  static readonly CALLSIGN = "BELL";
  private readonly tower: string;
  private readonly rounds: number;

  constructor(
    private readonly roster: Roster,
    private readonly escalation: Escalation,
    private readonly registry: StationRegistry,
    settings: Settings,
  ) {
    this.tower = settings.text("bell.tower");
    this.rounds = settings.number("bell.rounds");
  }

  rings(alarm: Alarm, at: Date): boolean {
    if (alarm.level !== "RED") return false;
    return this.roster.deskEmpty() || this.escalation.due(alarm, at);
  }

  pealFor(station: Station): Peal {
    return new Peal(this.tower, this.registry.profile(station).peal, this.rounds);
  }
}
