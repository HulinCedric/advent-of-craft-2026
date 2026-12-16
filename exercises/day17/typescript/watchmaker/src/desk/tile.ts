import type { Level } from "../history/level.js";
import type { Station } from "../station.js";

export class Tile {
  constructor(readonly station: Station, readonly level: Level, readonly recipient: string) {}

  get label(): string {
    return `${this.level}@${this.recipient}`;
  }
}
