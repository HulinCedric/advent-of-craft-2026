import type { Alarm } from "./alarm.js";

export class Escalation {
  constructor(private readonly patienceMs: number) {}

  due(alarm: Alarm, now: Date): boolean {
    if (alarm.level !== "RED" || !alarm.neverSigned()) return false;
    return alarm.redSince !== undefined && now.getTime() > alarm.redSince.getTime() + this.patienceMs;
  }
}
