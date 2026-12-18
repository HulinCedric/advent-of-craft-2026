import type { Station } from "../station.js";

export const KINDS = ["WATCH", "TRIP", "CLEAR"] as const;
export type Kind = (typeof KINDS)[number];

export interface Signal {
  readonly at: Date;
  readonly station: Station;
  readonly kind: Kind;
}
