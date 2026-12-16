export const STANDARD_HOLD_MS = 15 * 60 * 1000;

export class Signature {
  constructor(readonly at: Date, readonly holdMs: number) {}

  get until(): Date {
    return new Date(this.at.getTime() + this.holdMs);
  }

  holds(now: Date): boolean {
    return now.getTime() <= this.until.getTime();
  }
}
