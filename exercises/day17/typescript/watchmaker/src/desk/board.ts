import { BellTower } from "../bell/bell-tower.js";
import type { Alarm } from "../history/alarm.js";
import type { IncidentBook } from "../history/incident-book.js";
import type { Roster } from "./roster.js";
import type { Suppression } from "./suppression.js";
import { Tile } from "./tile.js";

export class Board {
  constructor(
    private readonly book: IncidentBook,
    private readonly roster: Roster,
    private readonly suppression: Suppression,
    private readonly bell: BellTower,
  ) {}

  paint(at: Date): Tile[] {
    return this.book.openAlarms()
      .filter((alarm) => !alarm.isSigned(at))
      .filter((alarm) => !this.suppression.hides(alarm, at))
      .sort((a, b) => a.openedAt.getTime() - b.openedAt.getTime())
      .flatMap((alarm) => {
        const name = this.recipient(alarm, at);
        return name === undefined ? [] : [new Tile(alarm.station, alarm.level, name)];
      });
  }

  private recipient(alarm: Alarm, at: Date): string | undefined {
    if (this.bell.rings(alarm, at)) return BellTower.CALLSIGN;
    return this.roster.clerk();
  }
}
