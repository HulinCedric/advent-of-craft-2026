import type { Station } from "../station.js";
import { Permit } from "./permit.js";

export class PermitOffice {
  private readonly permits = new Map<Station, Permit>();

  constructor(private readonly lengthMs: number) {}

  issue(station: Station, at: Date): void {
    this.permits.set(station, new Permit(station, at, new Date(at.getTime() + this.lengthMs)));
  }

  withdraw(station: Station): void {
    this.permits.delete(station);
  }

  covers(station: Station, at: Date): boolean {
    return this.permits.get(station)?.valid(at) ?? false;
  }
}
