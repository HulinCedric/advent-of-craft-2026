import { ControlRoom } from "../control-room.js";
import { type Station, stationNamed } from "../station.js";
import { Entry, stamp } from "./entry.js";

export class Report {
  constructor(
    readonly id: string,
    readonly station: Station,
    readonly events: readonly Entry[],
    readonly observation: Date,
  ) {}

  static parse(line: string): Report {
    const fields = line.trim().split(/\s*\|\s*/);
    if (fields.length !== 4) throw new Error("Expected date | station | events | observation");
    const [day, station, events, observation] = fields;
    stamp(day, "00:00:00");
    return new Report(day, stationNamed(station), events.split(",").map((event) => Entry.parse(day, event)),
      stamp(day, observation));
  }

  run(): ControlRoom {
    const room = new ControlRoom();
    let last = Number.NEGATIVE_INFINITY;
    for (const event of this.events) {
      if (event.at.getTime() < last || event.at.getTime() > this.observation.getTime()) {
        throw new Error(`${this.id}: check event order and observation time`);
      }
      room.accept(event.at, event.action, event.subject);
      last = event.at.getTime();
    }
    return room;
  }

  replay(): string {
    return this.run().screen(this.observation).find((tile) => tile.station === this.station)?.label ?? "DARK";
  }
}
