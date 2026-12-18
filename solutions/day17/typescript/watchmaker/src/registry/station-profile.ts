import type { Station } from "../station.js";

export interface StationProfile {
  readonly station: Station;
  readonly intakeMs: number;
  readonly holdMs?: number;
  readonly feeds?: Station;
  readonly code: string;
  readonly peal: string;
  readonly since: number;
}
