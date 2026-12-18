import type { Station } from "../station.js";

export class Permit {
  constructor(readonly station: Station, readonly issued: Date, readonly expires: Date) {}

  valid(at: Date): boolean {
    return at.getTime() < this.expires.getTime();
  }
}
